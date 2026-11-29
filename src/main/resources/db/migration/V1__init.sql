-- サウナ施設
CREATE TABLE saunas (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    prefecture  VARCHAR(20),
    area        VARCHAR(100),
    url         VARCHAR(500),
    memo        TEXT,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 訪問記録(感想)
CREATE TABLE visits (
    id               BIGINT    NOT NULL AUTO_INCREMENT PRIMARY KEY,
    sauna_id         BIGINT    NOT NULL,
    visited_on       DATE      NOT NULL,
    sauna_temp       INT,
    water_temp       INT,
    set_count        INT,
    rating_sauna     INT       NOT NULL,
    rating_water     INT       NOT NULL,
    rating_rest      INT       NOT NULL,
    rating_facility  INT       NOT NULL,
    rating_totonoi   INT       NOT NULL,
    crowd_level      INT,
    overall          INT       NOT NULL,
    comment          TEXT,
    created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_visits_sauna FOREIGN KEY (sauna_id) REFERENCES saunas (id) ON DELETE CASCADE
);

CREATE INDEX idx_visits_sauna_id ON visits (sauna_id);
CREATE INDEX idx_visits_visited_on ON visits (visited_on);

-- 行きたいリスト(1施設につき1件)
CREATE TABLE wishlist_items (
    id          BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    sauna_id    BIGINT      NOT NULL,
    status      VARCHAR(20) NOT NULL,
    priority    INT         NOT NULL,
    planned_on  DATE,
    reason      TEXT,
    created_at  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_wishlist_sauna UNIQUE (sauna_id),
    CONSTRAINT fk_wishlist_sauna FOREIGN KEY (sauna_id) REFERENCES saunas (id) ON DELETE CASCADE
);
