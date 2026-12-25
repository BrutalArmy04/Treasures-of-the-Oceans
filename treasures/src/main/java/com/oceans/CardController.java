package com.oceans;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    @GetMapping
    public List<CardView> all() {
        return DeckFactory.allCards().stream().map(CardView::of).toList();
    }
}
