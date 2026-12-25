package com.oceans;

public class TooManyGamesException extends RuntimeException {
    public TooManyGamesException(int maxGames) {
        super("The server is full: all " + maxGames + " games are in use. Please try again later.");
    }
}
