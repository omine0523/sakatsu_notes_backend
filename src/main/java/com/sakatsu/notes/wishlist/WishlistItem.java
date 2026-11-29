package com.sakatsu.notes.wishlist;

import com.sakatsu.notes.common.BaseEntity;
import com.sakatsu.notes.sauna.Sauna;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** 行きたいリストの項目 */
@Entity
@Table(name = "wishlist_items")
public class WishlistItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sauna_id", nullable = false, unique = true)
    private Sauna sauna;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WishlistStatus status;

    /** 優先度(1:低 〜 3:高) */
    @Column(nullable = false)
    private int priority;

    /** 行く予定日 */
    private LocalDate plannedOn;

    /** 行きたい理由・メモ */
    private String reason;

    protected WishlistItem() {
    }

    public WishlistItem(Sauna sauna, WishlistRequest req) {
        apply(sauna, req);
    }

    public void apply(Sauna sauna, WishlistRequest req) {
        this.sauna = sauna;
        this.status = req.status();
        this.priority = req.priority();
        this.plannedOn = req.plannedOn();
        this.reason = (req.reason() == null || req.reason().isBlank()) ? null : req.reason().strip();
    }

    public void changeStatus(WishlistStatus status) {
        this.status = status;
    }

    public Sauna getSauna() {
        return sauna;
    }

    public WishlistStatus getStatus() {
        return status;
    }

    public int getPriority() {
        return priority;
    }

    public LocalDate getPlannedOn() {
        return plannedOn;
    }

    public String getReason() {
        return reason;
    }
}
