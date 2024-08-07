package id.co.pandz.rest_jposs.dto;

import id.co.pandz.rest_jposs.constant.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseCodeDetail {
    private String sourceRc;
    private String targetRc;
    private Status status;
    private String description;
}
