
package com.mycompany.smartcollaborationplanner;

public class User {
    private String name;
    private int points = 0;

    public User(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public int getPoints() {
        return points;
    }

    public void completeTask() {
        points++;
    }

    public void decrementPoint() {
        points--;
    }

    
}
