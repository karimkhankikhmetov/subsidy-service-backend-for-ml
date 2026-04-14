package kz.example.creditservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiResponse {
    private String status;
    private String message;

    public static ApiResponse of(String message) {
        return new ApiResponse("ok", message);
    }
}
