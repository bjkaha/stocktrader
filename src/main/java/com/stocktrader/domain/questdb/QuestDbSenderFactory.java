package com.stocktrader.domain.questdb;

import io.questdb.client.Sender;

/**
 * A {@link Sender} is not thread-safe and is meant to be held by a single writer,
 * so this factory hands out a fresh instance per caller rather than exposing a shared bean.
 */
public class QuestDbSenderFactory {

    private final String confString;

    public QuestDbSenderFactory(String confString) {
        this.confString = confString;
    }

    public Sender newSender() {
        return Sender.fromConfig(confString);
    }
}
