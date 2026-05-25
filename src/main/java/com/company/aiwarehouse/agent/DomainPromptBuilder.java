package com.company.aiwarehouse.agent;

import io.jmix.core.MessageTools;
import io.jmix.core.Metadata;
import io.jmix.core.MetadataTools;
import io.jmix.core.metamodel.model.MetaClass;
import io.jmix.core.metamodel.model.MetaProperty;
import org.springframework.stereotype.Component;

@Component
public class DomainPromptBuilder {

    private final Metadata metadata;
    private final MetadataTools metadataTools;
    private final MessageTools messageTools;

    public DomainPromptBuilder(Metadata metadata,
                               MetadataTools metadataTools,
                               MessageTools messageTools) {
        this.metadata = metadata;
        this.metadataTools = metadataTools;
        this.messageTools = messageTools;
    }

    public String build(Class<?>... entityClasses) {
        StringBuilder sb = new StringBuilder("Domain model exposed by the tools:\n");
        for (Class<?> cls : entityClasses) {
            MetaClass mc = metadata.getClass(cls);
            sb.append("- ").append(mc.getName())
              .append(" (").append(messageTools.getEntityCaption(mc)).append(")\n");
            for (MetaProperty p : mc.getProperties()) {
                if (metadataTools.isSystem(p)) {
                    continue;
                }
                sb.append("    ")
                  .append(p.getName())
                  .append(" : ")
                  .append(p.getJavaType().getSimpleName())
                  .append("\n");
            }
        }
        return sb.toString();
    }
}
