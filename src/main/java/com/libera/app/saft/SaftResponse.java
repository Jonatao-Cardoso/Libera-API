package com.libera.app.saft;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SaftResponse {

    private String id;
    private String fileName;
    private String fileUrl;
    private String start;
    private String end;

}
