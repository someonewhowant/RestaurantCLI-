package com.restaurant.shell;

import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStyle;
import org.springframework.shell.jline.PromptProvider;
import org.springframework.stereotype.Component;

@Component
public class RestaurantPromptProvider implements PromptProvider {

    @Override
    public AttributedString getPrompt() {
        return new AttributedString("ХАРЧЕВНЯ ТРИ ТАРАКАНА> ",
            AttributedStyle.DEFAULT.foreground(AttributedStyle.CYAN));
    }
}
