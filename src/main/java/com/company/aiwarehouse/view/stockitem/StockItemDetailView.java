package com.company.aiwarehouse.view.stockitem;

import com.company.aiwarehouse.entity.StockItem;
import io.jmix.flowui.view.*;

@ViewController(id = "StockItem.detail")
@ViewDescriptor(path = "stock-item-detail-view.xml")
@EditedEntityContainer("stockItemDc")
@DialogMode(width = "32em")
@PrimaryDetailView(StockItem.class)
public class StockItemDetailView extends StandardDetailView<StockItem> {
}
