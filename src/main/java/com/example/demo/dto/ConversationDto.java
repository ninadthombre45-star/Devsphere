
package com.example.demo.dto;

import lombok.Data;

@Data
public class ConversationDto {

    Integer id;
    Integer otherUserId;
    String otherUsername;
    String otherFullName;
}

