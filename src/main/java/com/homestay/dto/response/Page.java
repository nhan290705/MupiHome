package com.homestay.dto.response;

import java.util.List;

public record Page(List<?> content,int page,int size,long totalElements,long totalPages){}
