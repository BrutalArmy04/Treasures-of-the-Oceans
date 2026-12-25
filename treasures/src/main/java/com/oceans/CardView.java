package com.oceans;

public record CardView(int id, String cardName, int speed, int size, int danger,
                       String imagePath, String description, String attribution,
                       String sourceUrl, String licenseUrl) {

    public static CardView of(Card c) {
        return new CardView(c.getId(), c.getName(), c.getSpeed(), c.getSize(), c.getDanger(),
                c.getImagePath(), c.getDescription(), c.getAttribution(),
                c.getSourceUrl(), c.getLicenseUrl());
    }
}
