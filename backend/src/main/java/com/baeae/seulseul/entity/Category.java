package com.baeae.seulseul.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"member_id", "name"}))
public class Category extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(length = 30, nullable = false)
    private String name;

    @Column(nullable = false)
    private int sortOrder;

    @Builder
    public Category(Member member, String name, int sortOrder) {
        this.member = member;
        this.name = name;
        this.sortOrder = sortOrder;
    }

}
