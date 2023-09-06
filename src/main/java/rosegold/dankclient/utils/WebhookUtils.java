package rosegold.dankclient.utils;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class WebhookUtils {
    public static class Field {
        public String name;
        public String value;
        public boolean inline;

        public Field(String name, String value, boolean inline) {
            this.name = name;
            this.value = value;
            this.inline = inline;
        }
    }

    public static class EmbedAuthor {
        public String name;
        public String url;
        public String icon_url;

        public EmbedAuthor(String name, String url, String icon_url) {
            this.name = name;
            this.url = url;
            this.icon_url = icon_url;
        }
    }

    public static class ObjWithUrlString {
        public String url;

        public ObjWithUrlString(String url) {
            this.url = url;
        }
    }

    public static class EmbedFooter {
        public String text;
        public String icon_url;

        public EmbedFooter(String text, String icon_url) {
            this.text = text;
            this.icon_url = icon_url;
        }

        public EmbedFooter(String text) {
            this.text = text;
        }
    }

    public static class Embed {
        public int color;
        public EmbedAuthor author;
        public String title;
        public String url;
        public String description;
        public ObjWithUrlString thumbnail;
        public ObjWithUrlString image;
        public EmbedFooter footer;
        public List<Field> fields = new ArrayList<>();

        public Embed(int color, String title, String url, String description) {
            this.color = color;
            this.title = title;
            this.url = url;
            this.description = description;
        }

        public Embed(int color, String title, String url, String description, EmbedFooter embedFooter) {
            this.color = color;
            this.title = title;
            this.url = url;
            this.description = description;
            this.footer = embedFooter;
        }
    }

    public String username;
    public String avatar_url;
    public String content;
    public List<Embed> embeds = new ArrayList<>();

    public String buildJson() {
        Gson gson = new Gson();
        return gson.toJson(this);
    }

    public void sendWebhook(HttpsUtils https) {
        https.sendMessage(buildJson());
    }
}
