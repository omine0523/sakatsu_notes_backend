package com.sakatsu.notes.sauna;

import com.sakatsu.notes.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** サウナ施設 */
@Entity
@Table(name = "saunas")
public class Sauna extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    /** 都道府県 */
    private String prefecture;

    /** 市区町村・最寄り駅などのエリア */
    private String area;

    private String url;

    private String memo;

    protected Sauna() {
    }

    public Sauna(SaunaRequest req) {
        apply(req);
    }

    public void apply(SaunaRequest req) {
        this.name = req.name().strip();
        this.prefecture = blankToNull(req.prefecture());
        this.area = blankToNull(req.area());
        this.url = blankToNull(req.url());
        this.memo = blankToNull(req.memo());
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.strip();
    }

    public String getName() {
        return name;
    }

    public String getPrefecture() {
        return prefecture;
    }

    public String getArea() {
        return area;
    }

    public String getUrl() {
        return url;
    }

    public String getMemo() {
        return memo;
    }
}
