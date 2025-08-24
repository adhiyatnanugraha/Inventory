package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvLocationTagging;
import com.sayurbox.backend.persistence.projection.LocationScan;
import com.sayurbox.backend.persistence.projection.LocationSkuSummariesScan;
import com.sayurbox.backend.persistence.repository.InvLocationTaggingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class InvLocationTaggingDao {

    @Autowired
    private InvLocationTaggingRepository locationTaggingRepository;

    public InvLocationTagging save(InvLocationTagging obj){
        return locationTaggingRepository.save(obj);
    }

    public List<InvLocationTagging> saveAll(List<InvLocationTagging> invLocationTaggingList){
        return locationTaggingRepository.saveAll(invLocationTaggingList);
    }

    public LocationScan getLocationContainer(Long containerId){
        return locationTaggingRepository.getLocationContainer(containerId);
    }

    public LocationScan getLocationPallet(Long palletId) {
        return locationTaggingRepository.getLocationPallet(palletId);
    }

    public LocationScan getLocationShelf(Long shelfId) {
        return locationTaggingRepository.getLocationShelf(shelfId);
    }

    public LocationSkuSummariesScan getSkuLocationSummariesBySummariesIdAndContainerId(Long summariesId, Long containerId){
        return locationTaggingRepository.getSkuLocationSummariesBySummariesIdAndContainerId(summariesId, containerId);
    }

    public List<InvLocationTagging> getInvLocationTaggingByContainerIn(List<Long> containerIdList){
        return locationTaggingRepository.getInvLocationTaggingByContainerInAndIsActiveTrue(containerIdList);
    }

    public List<InvLocationTagging> findByPalletAndIsActiveTrue(Long pallet) {
        return locationTaggingRepository.findByPalletAndIsActiveTrue(pallet);
    }

    public List<InvLocationTagging> findByContainerAndIsActiveTrue(Long container){
        return locationTaggingRepository.findByContainerAndIsActiveTrue(container);
    }

    public List<InvLocationTagging> findByShelfAndIsActiveTrue(Long shelf){
        return locationTaggingRepository.findByShelfAndIsActiveTrue(shelf);
    }

    public List<InvLocationTagging> findByPalletAndShelf(Long pallet, Long shelf) {
        return locationTaggingRepository.findByPalletAndShelf(pallet, shelf);
    }

}
