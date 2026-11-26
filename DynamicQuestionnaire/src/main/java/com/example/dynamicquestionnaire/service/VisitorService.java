package com.example.dynamicquestionnaire.service;

import com.example.dynamicquestionnaire.dao.VisitorDao;
import com.example.dynamicquestionnaire.dto.VisitorRequest;
import com.example.dynamicquestionnaire.entity.Visitor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VisitorService {

    @Autowired
    private VisitorDao visitorDao;

    public Visitor registerVisitor(VisitorRequest request) {
        if (visitorDao.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Visitor email already exists!");
        }

        Visitor visitor = new Visitor();
        visitor.setName(request.getName());
        visitor.setPhone(request.getPhone());
        visitor.setEmail(request.getEmail());
        visitor.setAge(request.getAge()); // 👈 寫入年齡資料

        return visitorDao.save(visitor);
    }
}