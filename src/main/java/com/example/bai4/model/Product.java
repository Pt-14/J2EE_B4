package com.example.bai4.model;

import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.Length;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    private int id;
    
    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;
    
    @Min(value = 1, message = "Giá sản phẩm không được nhỏ hơn 1")
    @Max(value = 9999999, message = "Giá sản phẩm không được vượt quá 9999999")
    private long price;
    
    @Length(max = 200, message = "Tên hình ảnh không quá 200 kí tự")
    private String image;
    
    private Category category;
}
