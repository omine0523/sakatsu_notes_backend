package com.sakatsu.notes.visit;

import com.sakatsu.notes.common.NotFoundException;
import com.sakatsu.notes.sauna.Sauna;
import com.sakatsu.notes.sauna.SaunaService;
import com.sakatsu.notes.wishlist.WishlistRepository;
import com.sakatsu.notes.wishlist.WishlistStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class VisitService {

    private final VisitRepository visitRepository;
    private final SaunaService saunaService;
    private final WishlistRepository wishlistRepository;

    public VisitService(VisitRepository visitRepository,
                        SaunaService saunaService,
                        WishlistRepository wishlistRepository) {
        this.visitRepository = visitRepository;
        this.saunaService = saunaService;
        this.wishlistRepository = wishlistRepository;
    }

    public List<VisitResponse> findAll(Long saunaId) {
        List<Visit> visits = (saunaId == null)
                ? visitRepository.findAllWithSauna()
                : visitRepository.findBySaunaIdWithSauna(saunaId);
        return visits.stream().map(VisitResponse::of).toList();
    }

    public VisitResponse findById(Long id) {
        return VisitResponse.of(getEntity(id));
    }

    /** 記録を作成し、行きたいリストに載っていれば「行った」に更新する */
    @Transactional
    public VisitResponse create(VisitRequest req) {
        Sauna sauna = saunaService.getEntity(req.saunaId());
        Visit visit = visitRepository.save(new Visit(sauna, req));
        wishlistRepository.findBySaunaId(sauna.getId())
                .filter(w -> w.getStatus() != WishlistStatus.VISITED)
                .ifPresent(w -> w.changeStatus(WishlistStatus.VISITED));
        return VisitResponse.of(visit);
    }

    @Transactional
    public VisitResponse update(Long id, VisitRequest req) {
        Visit visit = getEntity(id);
        Sauna sauna = saunaService.getEntity(req.saunaId());
        visit.apply(sauna, req);
        return VisitResponse.of(visitRepository.saveAndFlush(visit));
    }

    @Transactional
    public void delete(Long id) {
        visitRepository.delete(getEntity(id));
    }

    private Visit getEntity(Long id) {
        return visitRepository.findByIdWithSauna(id)
                .orElseThrow(() -> new NotFoundException("訪問記録が見つかりません (id=" + id + ")"));
    }
}
