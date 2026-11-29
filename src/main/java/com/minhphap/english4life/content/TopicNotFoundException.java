package com.minhphap.english4life.content;

public class TopicNotFoundException extends RuntimeException {
    public TopicNotFoundException(Long topicId) {
        super("Topic " + topicId + " not found");
    }
}
