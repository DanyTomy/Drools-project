package com.gtl.drools.service;
import com.gtl.drools.model.Data;

public interface DroolsService {
    
    Data processDynamicData(Data data, String agendaGroup);
}
