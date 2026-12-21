package cn.blockforge.orient.framework.pure;

import java.util.List;

/**
 * 一条配置警告：语言键 + 英文兜底 + 参数（都已是字符串）。
 * 纯内核不碰 Minecraft，交给上层用 {@code Component.translatableWithFallback} 按玩家语言显示；
 * 写日志时用 {@link #text()}（英文兜底按参数填好）。
 * 作者：mryt233（2026-11-01，前置检查 W5：警告不再写死中文）
 */
public final class ConfigWarning {
        private final java.lang.String key;
        private final java.lang.String fallback;
        private final java.util.List<java.lang.String> args;
        public java.lang.String key() { return key; }
        public java.lang.String fallback() { return fallback; }
        public java.util.List<java.lang.String> args() { return args; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            ConfigWarning value = (ConfigWarning) other;
            return true && java.util.Objects.equals(key, value.key) && java.util.Objects.equals(fallback, value.fallback) && java.util.Objects.equals(args, value.args);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(key);
            hash = 31 * hash + java.util.Objects.hashCode(fallback);
            hash = 31 * hash + java.util.Objects.hashCode(args);
            return hash;
        }

    public static final String PREFIX = "orient_framework.config.";

    public ConfigWarning (java.lang.String key, java.lang.String fallback, java.util.List<java.lang.String> args) {
        args = cn.blockforge.orient.framework.pure.Java8.copyList(args);
    
            this.key = key;
            this.fallback = fallback;
            this.args = args;
        }

    static ConfigWarning of(String name, String fallback, Object... args) {
        String[] text = new String[args.length];
        for (int i = 0; i < args.length; i++) {
            text[i] = String.valueOf(args[i]);
        }
        return new ConfigWarning(PREFIX + name, fallback, cn.blockforge.orient.framework.pure.Java8.list(text));
    }

    /** 英文兜底文本，参数按 %s 顺序填入（日志用）。 */
    public String text() {
        return String.format(fallback, args.toArray());
    }

    @Override
    public String toString() {
        return text();
    }
}
