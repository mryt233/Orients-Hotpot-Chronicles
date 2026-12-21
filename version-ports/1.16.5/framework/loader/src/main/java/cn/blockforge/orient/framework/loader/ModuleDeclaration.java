package cn.blockforge.orient.framework.loader;

import java.util.List;
import java.util.Set;

/** 内容模块声明：只描述身份与顺序，不产生注册副作用。作者：mryt233 */
public final class ModuleDeclaration {
        private final java.lang.String modId;
        private final java.lang.String contentNamespace;
        private final java.util.Set<java.lang.String> dependsOn;
        private final java.util.List<java.lang.String> configFiles;
        public java.lang.String modId() { return modId; }
        public java.lang.String contentNamespace() { return contentNamespace; }
        public java.util.Set<java.lang.String> dependsOn() { return dependsOn; }
        public java.util.List<java.lang.String> configFiles() { return configFiles; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            ModuleDeclaration value = (ModuleDeclaration) other;
            return true && java.util.Objects.equals(modId, value.modId) && java.util.Objects.equals(contentNamespace, value.contentNamespace) && java.util.Objects.equals(dependsOn, value.dependsOn) && java.util.Objects.equals(configFiles, value.configFiles);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(modId);
            hash = 31 * hash + java.util.Objects.hashCode(contentNamespace);
            hash = 31 * hash + java.util.Objects.hashCode(dependsOn);
            hash = 31 * hash + java.util.Objects.hashCode(configFiles);
            return hash;
        }
        @Override public String toString() { return "ModuleDeclaration[" + "modId=" + modId + ", contentNamespace=" + contentNamespace + ", dependsOn=" + dependsOn + ", configFiles=" + configFiles + "]"; }

    public ModuleDeclaration (java.lang.String modId, java.lang.String contentNamespace, java.util.Set<java.lang.String> dependsOn, java.util.List<java.lang.String> configFiles) {
        dependsOn = cn.blockforge.orient.framework.pure.Java8.copySet(dependsOn);
        configFiles = cn.blockforge.orient.framework.pure.Java8.copyList(configFiles);
    
            this.modId = modId;
            this.contentNamespace = contentNamespace;
            this.dependsOn = dependsOn;
            this.configFiles = configFiles;
        }
}