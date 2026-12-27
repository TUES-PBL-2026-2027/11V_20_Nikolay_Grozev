package com.example.catalog_notification_service.contact;

import com.example.catalog_notification_service.dto.PreferredChannel;
import org.springframework.stereotype.Component;

@Component
public class EmailStrategyCreator extends ContactStrategyCreator {

    @Override
    public PreferredChannel channel() {
        return PreferredChannel.EMAIL;
    }

    @Override
    protected ContactStrategy createStrategy() {
        return new EmailContactStrategy();
    }
}
