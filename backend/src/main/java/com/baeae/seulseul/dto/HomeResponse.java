package com.baeae.seulseul.dto;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class HomeResponse {

    private final List<HomeTaskResponse> late = new ArrayList<>();    // 늦음
    private final List<HomeTaskResponse> today = new ArrayList<>();   // 오늘
    private final List<HomeTaskResponse> soon = new ArrayList<>();    // 슬슬
    private final List<HomeTaskResponse> relaxed = new ArrayList<>(); // 여유

    public void add(HomeTaskResponse item) {
        switch (item.getStatus()) {
            case LATE -> late.add(item);
            case TODAY -> today.add(item);
            case SOON -> soon.add(item);
            case RELAXED -> relaxed.add(item);
        }
    }

}
