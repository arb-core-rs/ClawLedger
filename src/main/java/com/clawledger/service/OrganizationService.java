package com.clawledger.service;

import com.clawledger.common.ErrorCode;
import com.clawledger.common.exception.ApiException;
import com.clawledger.domain.Organization;
import com.clawledger.domain.OrganizationMember;
import com.clawledger.repository.OrganizationMemberRepository;
import com.clawledger.repository.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrganizationService {
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final AuditService auditService;

    public OrganizationService(
            OrganizationRepository organizationRepository,
            OrganizationMemberRepository organizationMemberRepository,
            AuditService auditService
    ) {
        this.organizationRepository = organizationRepository;
        this.organizationMemberRepository = organizationMemberRepository;
        this.auditService = auditService;
    }

    public List<Organization> listForUser(UUID userId) {
        return organizationMemberRepository.findByUserId(userId).stream()
                .map(member -> organizationRepository.findById(member.getOrganizationId()).orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    @Transactional
    public Organization create(UUID userId, String type, String name, String timezone, String locale, String currency) {
        Organization organization = new Organization();
        organization.setType(type);
        organization.setName(name);
        organization.setSlug(name.toLowerCase().replace(" ", "-") + "-" + UUID.randomUUID().toString().substring(0, 8));
        organization.setOwnerUserId(userId);
        organization.setStatus("active");
        organization.setTimezone(timezone);
        organization.setDefaultLocale(locale);
        organization.setDefaultCurrency(currency);
        organization = organizationRepository.save(organization);

        OrganizationMember member = new OrganizationMember();
        member.setOrganizationId(organization.getId());
        member.setUserId(userId);
        member.setRole("owner");
        member.setStatus("active");
        member.setJoinedAt(LocalDateTime.now());
        organizationMemberRepository.save(member);
        auditService.log(userId, "user", "organization", organization.getId(), "create", null, organization.getName());
        return organization;
    }

    public Organization require(UUID id, UUID userId) {
        organizationMemberRepository.findByOrganizationIdAndUserId(id, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.FORBIDDEN, "organization access denied"));
        return organizationRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "organization not found"));
    }
}
