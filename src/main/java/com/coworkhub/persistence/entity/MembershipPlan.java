package com.coworkhub.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "membership_plans")
@Getter
@Setter
@NoArgsConstructor
public class MembershipPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "included_hours_per_month", nullable = false)
    private int includedHoursPerMonth;

    /** Porcentaje (0 a 100) de descuento sobre la tarifa de las horas excedentes. */
    @Column(name = "overage_discount", nullable = false, precision = 5, scale = 2)
    private BigDecimal overageDiscount;

    @Column(name = "max_active_bookings", nullable = false)
    private int maxActiveBookings;

    @OneToMany(mappedBy = "plan")
    private List<Member> members = new ArrayList<>();
}
