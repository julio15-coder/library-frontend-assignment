package kigali.clinic.rw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.repository.OfficeRepository;

@Service 
public class OfficeService {

    @Autowired 
    private OfficeRepository officeRepo;


    public String saveOffice(Office office){

        //officeRepo.findByOfficeNub
          officeRepo.save(office);

          return "Office saved successfully";
    }
    
}
