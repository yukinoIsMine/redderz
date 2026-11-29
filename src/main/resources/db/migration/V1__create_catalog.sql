CREATE TABLE category (
  id   BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  slug VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE product (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(200)  NOT NULL,
  description TEXT,
  price       DECIMAL(12,2) NOT NULL,
  stock       INT           NOT NULL DEFAULT 0,
  image_url   VARCHAR(500),
  active      BOOLEAN       NOT NULL DEFAULT TRUE,
  category_id BIGINT        NOT NULL,
  created_at  DATETIME(6)   NOT NULL,
  CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category (id),
  CONSTRAINT chk_product_stock CHECK (stock >= 0),
  CONSTRAINT chk_product_price CHECK (price > 0)
);