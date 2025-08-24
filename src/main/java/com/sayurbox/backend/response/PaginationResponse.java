package com.sayurbox.backend.response;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PaginationResponse extends GenericResponse{
    private Object data;
    private Long totalEntries;


    public PaginationResponse(Boolean isSuccess, Object data, Long totalEntries) {
        super(isSuccess, null);
        this.data = data;
        this.totalEntries = totalEntries;
    }

    public PaginationResponse(Boolean isSuccess, Object data, String message, Long totalEntries) {
        super(isSuccess, message);
        this.data = data;
        this.totalEntries = totalEntries;
    }
}
