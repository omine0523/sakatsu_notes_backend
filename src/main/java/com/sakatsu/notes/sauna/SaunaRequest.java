package com.sakatsu.notes.sauna;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record SaunaRequest(
        @NotBlank(message = "施設名は必須です")
        @Size(max = 100, message = "施設名は100文字以内で入力してください")
        String name,

        @Size(max = 20)
        String prefecture,

        @Size(max = 100, message = "エリアは100文字以内で入力してください")
        String area,

        @Size(max = 500)
        @URL(message = "URLの形式が正しくありません")
        String url,

        @Size(max = 2000, message = "メモは2000文字以内で入力してください")
        String memo
) {
}
