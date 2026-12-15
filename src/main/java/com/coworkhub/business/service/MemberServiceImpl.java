package com.coworkhub.business.service;

import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.ForbiddenOperationException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.config.CustomUserDetails;
import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.enums.MemberStatus;
import com.coworkhub.persistence.enums.Role;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.MemberDtos.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepo;
    private final UserAccountRepository accountRepo;
    private final MembershipPlanRepository planRepo;
    private final BookingRepository bookingRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<MemberResponse> listMembers(String nombre, MemberStatus estado) {
        return memberRepo.search(nombre, estado).stream().map(this::toDto).toList();
    }

    @Override
    public MemberResponse getMember(Long id, CustomUserDetails currentUser) {
        checkOwnership(id, currentUser);
        return toDto(findMember(id));
    }

    @Override
    @Transactional
    public MemberResponse createMember(CreateMemberRequest req) {
        if (memberRepo.existsByDocumentNumber(req.documentNumber().trim())) {
            throw new BusinessRuleException("RN-11", "Ya existe un miembro con ese documento");
        }
        if (memberRepo.existsByEmailIgnoreCase(req.email().trim())) {
            throw new BusinessRuleException("RN-11", "Ya existe un miembro con ese email");
        }
        if (accountRepo.existsByUsernameIgnoreCase(req.username().trim())) {
            throw new BusinessRuleException("RN-11", "Ya existe una cuenta con ese nombre de usuario");
        }
        MembershipPlan plan = planRepo.findById(req.planId())
                .orElseThrow(() -> new ResourceNotFoundException("Plan de membresía no encontrado"));

        Member member = new Member();
        member.setDocumentNumber(req.documentNumber().trim());
        member.setFullName(req.fullName().trim());
        member.setEmail(req.email().trim());
        member.setStatus(MemberStatus.ACTIVE);
        member.setPlan(plan);
        member = memberRepo.save(member);

        UserAccount account = new UserAccount();
        account.setUsername(req.username().trim());
        account.setPassword(passwordEncoder.encode(req.password()));
        account.setRole(Role.MEMBER);
        account.setMember(member);
        accountRepo.save(account);

        return toDto(member, account.getUsername());
    }

    @Override
    @Transactional
    public MemberResponse updateMember(Long id, UpdateMemberRequest req) {
        Member member = findMember(id);
        if (memberRepo.existsByEmailIgnoreCaseAndIdNot(req.email().trim(), id)) {
            throw new BusinessRuleException("RN-11", "Ya existe otro miembro con ese email");
        }
        MembershipPlan plan = planRepo.findById(req.planId())
                .orElseThrow(() -> new ResourceNotFoundException("Plan de membresía no encontrado"));
        member.setFullName(req.fullName().trim());
        member.setEmail(req.email().trim());
        member.setPlan(plan);
        return toDto(memberRepo.save(member));
    }@Override
    @Transactional
    public MemberResponse changeStatus(Long id, MemberStatus status) {
        Member member = findMember(id);
        member.setStatus(status);
        return toDto(memberRepo.save(member));
    }

    @Override
    @Transactional
    public void deleteMember(Long id) {
        Member member = findMember(id);
        if (bookingRepo.existsByMemberId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar un miembro con reservas asociadas");
        }
        accountRepo.findByMemberId(id).ifPresent(accountRepo::delete);
        memberRepo.delete(member);
    }

    @Override
    public MonthlyConsumptionResponse getConsumption(Long id, YearMonth mes, CustomUserDetails currentUser) {
        checkOwnership(id, currentUser);
        Member member = findMember(id);
        LocalDateTime start = mes.atDay(1).atStartOfDay();
        LocalDateTime end = mes.plusMonths(1).atDay(1).atStartOfDay();

        List<Booking> bookings = bookingRepo.findMemberBookingsInMonth(id, start, end);
        BigDecimal usedHours = bookings.stream()
                .map(b -> BigDecimal.valueOf(Duration.between(b.getStartTime(), b.getEndTime()).toMinutes())
                        .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal included = BigDecimal.valueOf(member.getPlan().getIncludedHoursPerMonth());
        BigDecimal remaining = included.subtract(usedHours).max(BigDecimal.ZERO);
        BigDecimal overage = usedHours.subtract(included).max(BigDecimal.ZERO);

        return new MonthlyConsumptionResponse(
                member.getId(), member.getFullName(), mes.toString(),
                member.getPlan().getIncludedHoursPerMonth(), usedHours, remaining, overage
        );
    }

    private void checkOwnership(Long memberId, CustomUserDetails user) {
        if (user.getRole() == Role.MEMBER && !memberId.equals(user.getMemberId())) {
            throw new ForbiddenOperationException("Solo puedes consultar tus propios datos");
        }
    }

    private Member findMember(Long id) {
        return memberRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Miembro no encontrado"));
    }

    private MemberResponse toDto(Member m) {
        String username = accountRepo.findByMemberId(m.getId()).map(UserAccount::getUsername).orElse(null);
        return toDto(m, username);
    }

    private MemberResponse toDto(Member m, String username) {
        return new MemberResponse(m.getId(), m.getDocumentNumber(), m.getFullName(), m.getEmail(),
                m.getStatus(), m.getPlan().getId(), m.getPlan().getName(), username);
    }
}