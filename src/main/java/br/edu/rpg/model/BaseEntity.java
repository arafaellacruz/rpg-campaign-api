package br.edu.rpg.model;

/** Parent of every entity that has its own id (inheritance: written once, used by all). */
public abstract class BaseEntity {

    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
