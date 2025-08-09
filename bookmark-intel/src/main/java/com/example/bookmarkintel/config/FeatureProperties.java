package com.example.bookmarkintel.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "features")
public class FeatureProperties {

    private Ai ai = new Ai();
    private Exa exa = new Exa();

    public Ai getAi() { return ai; }
    public void setAi(Ai ai) { this.ai = ai; }

    public Exa getExa() { return exa; }
    public void setExa(Exa exa) { this.exa = exa; }

    public static class Ai {
        private boolean enabled = false;
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }

    public static class Exa {
        private boolean enabled = false;
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }
}