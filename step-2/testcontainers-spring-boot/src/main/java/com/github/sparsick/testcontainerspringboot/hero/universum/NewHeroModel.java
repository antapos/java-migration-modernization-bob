package com.github.sparsick.testcontainerspringboot.hero.universum;

/**
 * Form model for creating new heroes.
 * Uses a traditional class structure for Spring MVC form binding compatibility.
 */
public class NewHeroModel {

    private Hero hero;

    public NewHeroModel() {
        // Default constructor required for Spring MVC form binding
    }

    public Hero getHero() {
        return hero;
    }

    public void setHero(Hero hero) {
        this.hero = hero;
    }
}

// Made with Bob
