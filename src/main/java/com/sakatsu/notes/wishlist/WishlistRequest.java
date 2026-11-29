package com.sakatsu.notes.wishlist;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record WishlistRequest(
        @NotNull(message = "サウナ施設を選択してください")
        Long saunaId,

        @NotNull(message = "ステータスは必須です")
        WishlistStatus status,

        @NotNull(message = "優先度は必須です")
        @Min(value = 1, message = "優先度は1〜3で指定してください")
        @Max(value = 3, message = "優先度は1〜3で指定してください")
        Integer priority,

        LocalDate plannedOn,

        @Size(max = 2000, message = "メモは2000文字以内で入力してください")
        String reason
) {
}
