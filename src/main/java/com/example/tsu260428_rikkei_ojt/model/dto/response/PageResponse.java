package com.example.tsu260428_rikkei_ojt.model.dto.response;

import lombok.*;
import org.springframework.data.domain.Page;

import java.util.List;

// Khung dữ liệu trả về dùng chung cho các API danh sách có phân trang
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PageResponse<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;

    // Rút gọn đối tượng Page gốc của Spring về 6 thông tin phân trang cần thiết
    public static<T> PageResponse<T> from(Page<T> page){
        return PageResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

}
