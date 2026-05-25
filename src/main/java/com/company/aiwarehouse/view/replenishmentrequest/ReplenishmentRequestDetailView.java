package com.company.aiwarehouse.view.replenishmentrequest;

import com.company.aiwarehouse.entity.ReplenishmentRequest;
import com.company.aiwarehouse.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.*;

@Route(value = "replenishmentRequests/:id", layout = MainView.class)
@ViewController(id = "ReplenishmentRequest.detail")
@ViewDescriptor(path = "replenishment-request-detail-view.xml")
@EditedEntityContainer("replenishmentRequestDc")
public class ReplenishmentRequestDetailView extends StandardDetailView<ReplenishmentRequest> {
}
