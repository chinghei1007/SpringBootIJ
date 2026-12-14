package com.example.springbootij.dto;

import com.example.springbootij.entity.UserGroupMembership.MembershipRole;

public record MembershipSummary(String groupName, String username, MembershipRole role) {
}