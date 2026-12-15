package com.coworkhub.business.service;

import com.coworkhub.config.CustomUserDetails;
import com.coworkhub.persistence.enums.MemberStatus;
import com.coworkhub.presentation.dto.MemberDtos.*;
import java.time.YearMonth;
import java.util.List;

public interface MemberService {
    List<MemberResponse> listMembers(String nombre, MemberStatus estado);
    MemberResponse getMember(Long id, CustomUserDetails currentUser);
    MemberResponse createMember(CreateMemberRequest req);
    MemberResponse updateMember(Long id, UpdateMemberRequest req);
    MemberResponse changeStatus(Long id, MemberStatus status);
    void deleteMember(Long id);
    MonthlyConsumptionResponse getConsumption(Long id, YearMonth mes, CustomUserDetails currentUser);
}
