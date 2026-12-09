package com.minimarket.demos;

import java.util.List;

import com.minimarket.utils.CollectionUtils;

// Lab 6 - bài 2 - (d) gọi thử filter(List.of(1, 2, 3, 4), n -> n % 2 == 0).
public class Lab6_Q2_D_FilterDemo {
    public static void main(String[] args) {
        List<Integer> evenNumbers = CollectionUtils.filter(List.of(1, 2, 3, 4), n -> n % 2 == 0);

        System.out.println(evenNumbers);
    }
}
