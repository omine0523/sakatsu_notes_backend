package com.sakatsu.notes.sauna;

import com.sakatsu.notes.common.NotFoundException;
import com.sakatsu.notes.visit.VisitRepository;
import com.sakatsu.notes.visit.VisitStats;
import com.sakatsu.notes.wishlist.WishlistItem;
import com.sakatsu.notes.wishlist.WishlistRepository;
import com.sakatsu.notes.wishlist.WishlistStatus;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SaunaService {

    private final SaunaRepository saunaRepository;
    private final VisitRepository visitRepository;
    private final WishlistRepository wishlistRepository;

    public SaunaService(SaunaRepository saunaRepository,
                        VisitRepository visitRepository,
                        WishlistRepository wishlistRepository) {
        this.saunaRepository = saunaRepository;
        this.visitRepository = visitRepository;
        this.wishlistRepository = wishlistRepository;
    }

    public List<SaunaResponse> findAll() {
        Map<Long, VisitStats> stats = visitRepository.statsBySauna().stream()
                .collect(Collectors.toMap(VisitStats::saunaId, Function.identity()));
        Map<Long, WishlistStatus> wishlist = wishlistRepository.findAll().stream()
                .collect(Collectors.toMap(w -> w.getSauna().getId(), WishlistItem::getStatus));

        return saunaRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(s -> SaunaResponse.of(s, stats.get(s.getId()), wishlist.get(s.getId())))
                .toList();
    }

    public SaunaResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public SaunaResponse create(SaunaRequest req) {
        return toResponse(saunaRepository.save(new Sauna(req)));
    }

    @Transactional
    public SaunaResponse update(Long id, SaunaRequest req) {
        Sauna sauna = getEntity(id);
        sauna.apply(req);
        return toResponse(saunaRepository.saveAndFlush(sauna));
    }

    @Transactional
    public void delete(Long id) {
        saunaRepository.delete(getEntity(id));
    }

    public Sauna getEntity(Long id) {
        return saunaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("サウナ施設が見つかりません (id=" + id + ")"));
    }

    private SaunaResponse toResponse(Sauna s) {
        VisitStats stats = visitRepository.statsForSauna(s.getId()).orElse(null);
        WishlistStatus status = wishlistRepository.findBySaunaId(s.getId())
                .map(WishlistItem::getStatus)
                .orElse(null);
        return SaunaResponse.of(s, stats, status);
    }
}
