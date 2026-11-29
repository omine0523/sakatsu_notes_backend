package com.sakatsu.notes.visit;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record VisitRequest(
        @NotNull(message = "サウナ施設を選択してください")
        Long saunaId,

        @NotNull(message = "訪問日は必須です")
        @PastOrPresent(message = "訪問日に未来の日付は指定できません")
        LocalDate visitedOn,

        @Min(value = 30, message = "サウナ温度は30〜150℃で入力してください")
        @Max(value = 150, message = "サウナ温度は30〜150℃で入力してください")
        Integer saunaTemp,

        @Min(value = 0, message = "水風呂温度は0〜40℃で入力してください")
        @Max(value = 40, message = "水風呂温度は0〜40℃で入力してください")
        Integer waterTemp,

        @Min(value = 1, message = "セット数は1〜20で入力してください")
        @Max(value = 20, message = "セット数は1〜20で入力してください")
        Integer setCount,

        @NotNull(message = "サウナ室の評価は必須です") @Min(1) @Max(5)
        Integer ratingSauna,

        @NotNull(message = "水風呂の評価は必須です") @Min(1) @Max(5)
        Integer ratingWater,

        @NotNull(message = "休憩・外気浴の評価は必須です") @Min(1) @Max(5)
        Integer ratingRest,

        @NotNull(message = "施設・清潔感の評価は必須です") @Min(1) @Max(5)
        Integer ratingFacility,

        @NotNull(message = "ととのい度の評価は必須です") @Min(1) @Max(5)
        Integer ratingTotonoi,

        @Min(1) @Max(5)
        Integer crowdLevel,

        @NotNull(message = "総合評価は必須です") @Min(1) @Max(5)
        Integer overall,

        @Size(max = 5000, message = "感想は5000文字以内で入力してください")
        String comment
) {
}
