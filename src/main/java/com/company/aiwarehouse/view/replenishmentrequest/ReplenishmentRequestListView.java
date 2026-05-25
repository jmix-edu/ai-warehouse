package com.company.aiwarehouse.view.replenishmentrequest;

import com.company.aiwarehouse.entity.ReplenishmentRequest;
import com.company.aiwarehouse.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.*;

@Route(value = "replenishmentRequests", layout = MainView.class)
@ViewController(id = "ReplenishmentRequest.list")
@ViewDescriptor(path = "replenishment-request-list-view.xml")
@LookupComponent("replenishmentRequestsDataGrid")
@DialogMode(width = "64em")
public class ReplenishmentRequestListView extends StandardListView<ReplenishmentRequest> {
}
