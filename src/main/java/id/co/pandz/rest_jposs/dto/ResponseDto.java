package id.co.pandz.rest_jposs.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
public class ResponseDto<T> {
    private String status;
    private String message;
    private String responseCode;
    private T data;

    public ResponseDto(String status, String message) {
        this(status, message, null, null);
    }

    public ResponseDto(String status, String message, T data) {
        this(status, message, null, data);
    }

    public ResponseDto(String status, String message, String rc) {
        this(status, message, rc, null);
    }

    public ResponseDto(String status, String message, String rc, T data) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.responseCode = rc;
    }
}
