package com.vti.entity;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "group_account")
public class GroupAccount {

    @EmbeddedId
    private GroupAccountId id;

    @ManyToOne
    @MapsId("groupId")
    @JoinColumn(name = "group_id")
    private Group group;

    @ManyToOne
    @MapsId("accountId")
    @JoinColumn(name = "account_id")
    private Account account;

    @Column(name = "join_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date joinDate;

    public GroupAccount() {
    }

    public GroupAccount(Group group, Account account) {
        this.id = new GroupAccountId(group.getId(), account.getId());
        this.group = group;
        this.account = account;
        this.joinDate = new Date();
    }

    public GroupAccountId getId() {
        return id;
    }

    public void setId(GroupAccountId id) {
        this.id = id;
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public Date getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(Date joinDate) {
        this.joinDate = joinDate;
    }

    @Override
    public String toString() {
        return "GroupAccount{group=" + (group != null ? group.getName() : "null")
                + ", account=" + (account != null ? account.getUsername() : "null")
                + ", joinDate=" + joinDate + '}';
    }
}
