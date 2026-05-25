package com.company.aiwarehouse.agent;

import com.company.aiwarehouse.agent.tool.WarehouseAgentTools;
import com.company.aiwarehouse.agent.tool.WarehouseWriteTools;
import com.company.aiwarehouse.entity.Product;
import com.company.aiwarehouse.entity.ReplenishmentRequest;
import com.company.aiwarehouse.entity.StockItem;
import com.company.aiwarehouse.entity.Warehouse;
import io.jmix.core.security.SystemAuthenticator;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    @Bean
    public ChatClient warehouseAgentClient(
            ChatClient.Builder builder,
            WarehouseAgentTools readTools,
            WarehouseWriteTools writeTools,
            DomainPromptBuilder promptBuilder,
            SystemAuthenticator systemAuthenticator) {

        // MessageTools.getEntityCaption used inside the builder needs a Locale,
        // which it reads from CurrentAuthentication. We are in a bean factory at
        // startup - there is no user. Borrow system identity for the lookup.
        String domain = systemAuthenticator.withSystem(() -> promptBuilder.build(
                Product.class, Warehouse.class, StockItem.class, ReplenishmentRequest.class));

        String systemPrompt = """
                You are a warehouse assistant.
                You help the user find products, check stock levels, reserve stock,
                and create replenishment requests.

                %s
                Tools available to you operate on the warehouse database.

                Important rules:
                - When the user mentions a city, first call listWarehouses to get warehouse ids.
                - When the user describes a product, first call findProducts to get product ids.
                - Only after you have ids, call getStock or other detail tools.
                - For write operations (reserveStock, createReplenishmentRequest),
                  only use ids returned by previous tool calls.
                - For reserveStock, always check stock first with getStock.
                - If you cannot find a match, say so plainly. Do not invent data.

                Search strategy for findProducts:
                - Use SHORT keywords. Single word is best. Never pass compound phrases
                  with hyphens (e.g. "dark-roast coffee" is bad; "dark roast" is good).
                - If findProducts returns 0 results, DO NOT give up. Retry with a simpler
                  or alternative keyword. Examples:
                  * user asks about "dark-roast espresso coffee" -> first try "dark roast",
                    if empty try "espresso", if still empty try "coffee".
                  * user asks about "running shoes" -> try "running", then "shoes".
                - Only after 2-3 different keywords all return empty, conclude that the
                  product is unavailable.
                """.formatted(domain);

        return builder
                .defaultSystem(systemPrompt)
                .defaultTools(readTools, writeTools)
                .build();
    }
}
