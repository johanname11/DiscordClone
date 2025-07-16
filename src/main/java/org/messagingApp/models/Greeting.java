package org.messagingApp.models;

public class Greeting {

    /**
     * Simple message wrapper for greetings.
     */
    private String content;


    /** Default constructor. */
    public Greeting() {
    }
    /**
     * @param content the greeting text
     */
    public Greeting(String content) {
        this.content = content;
    }
    /** @return the greeting content */
    public String getContent() {
        return content;
    }

}
