package com.sakatsu.notes.wishlist;

import com.sakatsu.notes.common.ConflictException;
import com.sakatsu.notes.common.NotFoundException;
import com.sakatsu.notes.sauna.Sauna;
import com.sakatsu.notes.sauna.SaunaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class WishlistService {

    /** ステータス順 → 優先度の高い順 → 予定日の近い順(未定は後ろ) */
    private static final Comparator<WishlistItem> ORDER = Comparator
            .comparing(WishlistItem::getStatus)
            .thenComparing(WishlistItem::getPriority, Comparator.reverseOrder())
            .thenComparing(WishlistItem::getPlannedOn, Comparator.nullsLast(Comparator.<LocalDate>naturalOrder()))
            .thenComparing(WishlistItem::getId);

    private final WishlistRepository wishlistRepository;
    private final SaunaService saunaService;

    public WishlistService(WishlistRepository wishlistRepository, SaunaService saunaService) {
        this.wishlistRepository = wishlistRepository;
        this.saunaService = saunaService;
    }

    public List<WishlistResponse> findAll(WishlistStatus status) {
        return wishlistRepository.findAllWithSauna().stream()
                .filter(w -> status == null || w.getStatus() == status)
                .sorted(ORDER)
                .map(WishlistResponse::of)
                .toList();
    }

    @Transactional
    public WishlistResponse create(WishlistRequest req) {
        if (wishlistRepository.existsBySaunaId(req.saunaId())) {
            throw new ConflictException("この施設はすでに行きたいリストに登録されています");
        }
        Sauna sauna = saunaService.getEntity(req.saunaId());
        return WishlistResponse.of(wishlistRepository.save(new WishlistItem(sauna, req)));
    }

    @Transactional
    public WishlistResponse update(Long id, WishlistRequest req) {
        WishlistItem item = getEntity(id);
        if (!Objects.equals(item.getSauna().getId(), req.saunaId())
                && wishlistRepository.existsBySaunaId(req.saunaId())) {
            throw new ConflictException("この施設はすでに行きたいリストに登録されています");
        }
        Sauna sauna = saunaService.getEntity(req.saunaId());
        item.apply(sauna, req);
        return WishlistResponse.of(wishlistRepository.saveAndFlush(item));
    }

    @Transactional
    public void delete(Long id) {
        wishlistRepository.delete(getEntity(id));
    }

    private WishlistItem getEntity(Long id) {
        return wishlistRepository.findByIdWithSauna(id)
                .orElseThrow(() -> new NotFoundException("行きたいリストの項目が見つかりません (id=" + id + ")"));
    }
}
