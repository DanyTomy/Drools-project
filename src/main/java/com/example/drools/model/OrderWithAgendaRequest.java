package com.example.drools.model;

public class OrderWithAgendaRequest {
    
    private Order order;
    private String agendaGroup;
    
    public OrderWithAgendaRequest() {
    }
    
    public OrderWithAgendaRequest(Order order, String agendaGroup) {
        this.order = order;
        this.agendaGroup = agendaGroup;
    }
    
    public Order getOrder() {
        return order;
    }
    
    public void setOrder(Order order) {
        this.order = order;
    }
    
    public String getAgendaGroup() {
        return agendaGroup;
    }
    
    public void setAgendaGroup(String agendaGroup) {
        this.agendaGroup = agendaGroup;
    }
    
    @Override
    public String toString() {
        return "OrderWithAgendaRequest{" +
                "order=" + order +
                ", agendaGroup='" + agendaGroup + '\'' +
                '}';
    }
}