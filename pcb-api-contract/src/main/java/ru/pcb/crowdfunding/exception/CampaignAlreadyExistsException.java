package ru.pcb.crowdfunding.exception;

public class CampaignAlreadyExistsException extends RuntimeException {
    public CampaignAlreadyExistsException(String title) {
        super("Campaign with title='" + title + "' already exists");
    }
}