package com.homestay.dto.response;

import java.time.OffsetDateTime;

public record Result(boolean success,String message,Object data,String errorCode,OffsetDateTime timestamp){}
