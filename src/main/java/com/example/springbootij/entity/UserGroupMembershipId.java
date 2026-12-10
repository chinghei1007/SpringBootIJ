package com.example.springbootij.entity;

import lombok.*;
import java.io.Serializable;

// Names match the @Id fields on UserGroupMembership; types match their entity IDs.
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class UserGroupMembershipId implements Serializable {
    private Long group;
    private Long user;
}
