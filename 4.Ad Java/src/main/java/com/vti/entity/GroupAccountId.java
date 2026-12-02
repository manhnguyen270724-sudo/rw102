package com.vti.entity;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/**
 * Khóa chính phức hợp (group_id + account_id) cho bảng group_account.
 */
@Embeddable
public class GroupAccountId implements Serializable {

    @Column(name = "group_id")
    private int groupId;

    @Column(name = "account_id")
    private int accountId;

    public GroupAccountId() {
    }

    public GroupAccountId(int groupId, int accountId) {
        this.groupId = groupId;
        this.accountId = accountId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GroupAccountId that = (GroupAccountId) o;
        return groupId == that.groupId && accountId == that.accountId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupId, accountId);
    }

    @Override
    public String toString() {
        return "GroupAccountId{groupId=" + groupId + ", accountId=" + accountId + '}';
    }
}
