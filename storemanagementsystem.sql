-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jun 17, 2026 at 03:50 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `storemanagementsystem`
--

-- --------------------------------------------------------

--
-- Table structure for table `inventory`
--

CREATE TABLE `inventory` (
  `inventory_id` varchar(10) NOT NULL,
  `product_id` varchar(10) DEFAULT NULL,
  `location_id` varchar(10) DEFAULT NULL,
  `quantity` int(11) DEFAULT 0,
  `user_id` varchar(10) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `inventory`
--

INSERT INTO `inventory` (`inventory_id`, `product_id`, `location_id`, `quantity`, `user_id`) VALUES
('INV00001', 'P00001', 'S1L1', 100, 'SK001'),
('INV00002', 'P00001', 'S1L2', 92, 'C001'),
('INV00003', 'P00002', 'S1L1', 200, 'SK001'),
('INV00004', 'P00002', 'S1L2', 44, 'C001');

-- --------------------------------------------------------

--
-- Table structure for table `inventory_transaction`
--

CREATE TABLE `inventory_transaction` (
  `transaction_id` int(6) NOT NULL,
  `product_id` varchar(10) DEFAULT NULL,
  `inventory_id` varchar(10) DEFAULT NULL,
  `transaction_type` varchar(50) DEFAULT NULL,
  `transaction_desc` varchar(100) DEFAULT NULL,
  `quantity` int(11) DEFAULT NULL,
  `date` datetime DEFAULT current_timestamp(),
  `from_location` varchar(100) DEFAULT NULL,
  `to_location` varchar(100) DEFAULT NULL,
  `reference_id` varchar(30) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `inventory_transaction`
--

INSERT INTO `inventory_transaction` (`transaction_id`, `product_id`, `inventory_id`, `transaction_type`, `transaction_desc`, `quantity`, `date`, `from_location`, `to_location`, `reference_id`) VALUES
(1, 'P00001', 'INV00001', 'Replenishment', 'Stock Receipt from Supplier', 100, '2026-06-15 14:16:30', 'Supplier', 'S1L1', 'SK001'),
(2, 'P00001', 'INV00002', 'Transfer', 'Replenished Showcase from Storeroom', 50, '2026-06-15 14:16:55', 'S1L1', 'S1L2', 'SK001'),
(3, 'P00001', 'INV00002', 'Sales', 'Sales', 1, '2026-06-15 17:01:28', 'S1L2', 'Customer', '1'),
(4, 'P00002', 'INV00003', 'Replenishment', 'Stock Receipt from Supplier', 100, '2026-06-15 17:06:59', 'Supplier', 'S1L1', 'SK001'),
(5, 'P00002', 'INV00004', 'Transfer', 'Replenished Showcase from Storeroom', 50, '2026-06-15 17:07:20', 'S1L1', 'S1L2', 'SK001'),
(6, 'P00002', 'INV00003', 'Replenishment', 'Stock Receipt from Supplier', 150, '2026-06-15 17:08:07', 'Supplier', 'S1L1', 'SK001'),
(7, 'P00001', 'INV00002', 'Transfer', 'Replenished Showcase from Storeroom', 30, '2026-06-15 17:08:37', 'S1L1', 'S1L2', 'SK001'),
(8, 'P00002', 'INV00004', 'Sales', 'Sales', 1, '2026-06-15 17:11:53', 'S1L2', 'Customer', '2'),
(9, 'P00001', 'INV00002', 'Sales', 'Customer Checkout', 1, '2026-06-15 17:56:53', 'S1L2', 'Customer', 'S0001-15062026'),
(10, 'P00001', 'INV00002', 'Sales', 'Customer Checkout', 5, '2026-06-15 17:58:33', 'S1L2', 'Customer', 'S0002-15062026'),
(11, 'P00002', 'INV00004', 'Sales', 'Customer Checkout', 5, '2026-06-15 17:58:33', 'S1L2', 'Customer', 'S0002-15062026'),
(12, 'P00001', 'INV00001', 'Replenishment', 'Stock Receipt from Supplier', 100, '2026-06-16 19:45:13', 'Supplier', 'S1L1', 'SK001'),
(13, 'P00001', 'INV00002', 'Transfer', 'Replenished Showcase from Storeroom', 20, '2026-06-16 19:46:23', 'S1L1', 'S1L2', 'SK001'),
(14, 'P00001', 'INV00002', 'Sales', 'Customer Checkout', 1, '2026-06-16 22:55:00', 'S1L2', 'Customer', 'S0001-16062026');

-- --------------------------------------------------------

--
-- Table structure for table `location`
--

CREATE TABLE `location` (
  `location_id` varchar(10) NOT NULL,
  `location_name` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `location`
--

INSERT INTO `location` (`location_id`, `location_name`) VALUES
('S1L1', 'Shop 1 - Storeroom'),
('S1L2', 'Shop 1 - Showcase'),
('S2L1', 'Shop 2 - Storeroom');

-- --------------------------------------------------------

--
-- Table structure for table `product`
--

CREATE TABLE `product` (
  `product_id` varchar(10) NOT NULL,
  `product_name` varchar(100) NOT NULL,
  `product_desc` varchar(150) DEFAULT NULL,
  `category` varchar(100) DEFAULT NULL,
  `brand` varchar(100) DEFAULT NULL,
  `standard_price` decimal(10,2) DEFAULT NULL,
  `stock_quantity` int(11) DEFAULT 0,
  `min_stock` int(11) DEFAULT 0,
  `supplier_id` varchar(10) DEFAULT NULL,
  `price_start_date` date DEFAULT NULL,
  `price_end_date` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `product`
--

INSERT INTO `product` (`product_id`, `product_name`, `product_desc`, `category`, `brand`, `standard_price`, `stock_quantity`, `min_stock`, `supplier_id`, `price_start_date`, `price_end_date`) VALUES
('P00001', 'Oppo Bud', 'Oppo Earbud', 'Earphone', 'Oppo', 50.00, 0, 100, 'S00001', '2026-06-15', '2026-12-31'),
('P00002', 'Iphone 17', 'Iphone 17 Silver', 'Smartphone', 'Apple', 5000.00, 0, 100, 'S00002', '2026-06-15', '2026-10-31'),
('P00003', 'Samsung A8', 'Samsung Tab A8', 'Tablet', 'Samsung', 1500.00, 0, 50, 'S00002', '2026-06-16', '2026-12-31');

-- --------------------------------------------------------

--
-- Table structure for table `purchase`
--

CREATE TABLE `purchase` (
  `purchase_id` varchar(30) NOT NULL,
  `user_id` varchar(10) DEFAULT NULL,
  `order_date` datetime DEFAULT current_timestamp(),
  `total_cost` decimal(15,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `purchase`
--

INSERT INTO `purchase` (`purchase_id`, `user_id`, `order_date`, `total_cost`) VALUES
('P0001-16062026', 'SK001', '2026-06-16 19:45:13', 5000.00);

-- --------------------------------------------------------

--
-- Table structure for table `purchase_detail`
--

CREATE TABLE `purchase_detail` (
  `purchase_details_id` varchar(50) NOT NULL,
  `product_id` varchar(10) DEFAULT NULL,
  `purchase_id` varchar(30) NOT NULL,
  `quantity` int(11) DEFAULT NULL,
  `unit_cost` decimal(10,2) DEFAULT NULL,
  `subtotal_purchase` decimal(15,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `purchase_detail`
--

INSERT INTO `purchase_detail` (`purchase_details_id`, `product_id`, `purchase_id`, `quantity`, `unit_cost`, `subtotal_purchase`) VALUES
('P0001-16062026-PD001', 'P00001', 'P0001-16062026', 100, 50.00, 5000.00);

-- --------------------------------------------------------

--
-- Table structure for table `sales`
--

CREATE TABLE `sales` (
  `sales_id` varchar(30) NOT NULL,
  `user_id` varchar(10) DEFAULT NULL,
  `sales_date` datetime DEFAULT current_timestamp(),
  `total_amount` decimal(15,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `sales`
--

INSERT INTO `sales` (`sales_id`, `user_id`, `sales_date`, `total_amount`) VALUES
('S0001-15062026', 'C001', '2026-06-15 17:56:53', 50.00),
('S0001-16062026', 'C001', '2026-06-16 22:55:00', 50.00),
('S0002-15062026', 'C001', '2026-06-15 17:58:33', 25250.00);

-- --------------------------------------------------------

--
-- Table structure for table `sales_detail`
--

CREATE TABLE `sales_detail` (
  `sales_detail_id` varchar(50) NOT NULL,
  `product_id` varchar(10) DEFAULT NULL,
  `sales_id` varchar(30) DEFAULT NULL,
  `quantity` int(11) DEFAULT NULL,
  `subtotal` decimal(15,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `sales_detail`
--

INSERT INTO `sales_detail` (`sales_detail_id`, `product_id`, `sales_id`, `quantity`, `subtotal`) VALUES
('S0001-15062026-SD001', 'P00001', 'S0001-15062026', 1, 50.00),
('S0001-16062026-SD001', 'P00001', 'S0001-16062026', 1, 50.00),
('S0002-15062026-SD001', 'P00001', 'S0002-15062026', 5, 250.00),
('S0002-15062026-SD002', 'P00002', 'S0002-15062026', 5, 25000.00);

-- --------------------------------------------------------

--
-- Table structure for table `supplier`
--

CREATE TABLE `supplier` (
  `supplier_id` varchar(10) NOT NULL,
  `supplier_name` varchar(100) NOT NULL,
  `supplier_phNumber` varchar(20) NOT NULL,
  `supplier_email` varchar(100) DEFAULT NULL,
  `supplier_address` varchar(150) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `supplier`
--

INSERT INTO `supplier` (`supplier_id`, `supplier_name`, `supplier_phNumber`, `supplier_email`, `supplier_address`) VALUES
('S00001', 'Ali', '0123', 'ali@gmail.com', 'kuala nerus terengganu'),
('S00002', 'maik', '0123', 'maik@gmail.com', 'butterworth pulau pinang');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` varchar(10) NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `phone_number` varchar(20) NOT NULL,
  `role` varchar(15) DEFAULT NULL,
  `password` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `name`, `email`, `phone_number`, `role`, `password`) VALUES
('A001', 'John', 'a001@gmail.com', '0123', 'Owner', '123'),
('C001', 'Adam', 'adam@gmail.com', '0123', 'Cashier', '123'),
('S001', 'Jane', 'jane@gmail.com', '0123', 'Supervisor', '123'),
('SK001', 'Smith', 'smith@gmail.com', '0123', 'Store Keeper', '123');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `inventory`
--
ALTER TABLE `inventory`
  ADD PRIMARY KEY (`inventory_id`),
  ADD KEY `product_id` (`product_id`),
  ADD KEY `location_id` (`location_id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `inventory_transaction`
--
ALTER TABLE `inventory_transaction`
  ADD PRIMARY KEY (`transaction_id`),
  ADD KEY `product_id` (`product_id`),
  ADD KEY `inventory_id` (`inventory_id`);

--
-- Indexes for table `location`
--
ALTER TABLE `location`
  ADD PRIMARY KEY (`location_id`);

--
-- Indexes for table `product`
--
ALTER TABLE `product`
  ADD PRIMARY KEY (`product_id`),
  ADD KEY `supplier_id` (`supplier_id`);

--
-- Indexes for table `purchase`
--
ALTER TABLE `purchase`
  ADD PRIMARY KEY (`purchase_id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `purchase_detail`
--
ALTER TABLE `purchase_detail`
  ADD PRIMARY KEY (`purchase_details_id`),
  ADD KEY `product_id` (`product_id`),
  ADD KEY `purchase_id` (`purchase_id`);

--
-- Indexes for table `sales`
--
ALTER TABLE `sales`
  ADD PRIMARY KEY (`sales_id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `sales_detail`
--
ALTER TABLE `sales_detail`
  ADD PRIMARY KEY (`sales_detail_id`),
  ADD KEY `product_id` (`product_id`),
  ADD KEY `sales_id` (`sales_id`);

--
-- Indexes for table `supplier`
--
ALTER TABLE `supplier`
  ADD PRIMARY KEY (`supplier_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `inventory_transaction`
--
ALTER TABLE `inventory_transaction`
  MODIFY `transaction_id` int(6) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `inventory`
--
ALTER TABLE `inventory`
  ADD CONSTRAINT `inventory_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `inventory_ibfk_2` FOREIGN KEY (`location_id`) REFERENCES `location` (`location_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `inventory_ibfk_3` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `inventory_transaction`
--
ALTER TABLE `inventory_transaction`
  ADD CONSTRAINT `inventory_transaction_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`),
  ADD CONSTRAINT `inventory_transaction_ibfk_2` FOREIGN KEY (`inventory_id`) REFERENCES `inventory` (`inventory_id`);

--
-- Constraints for table `product`
--
ALTER TABLE `product`
  ADD CONSTRAINT `product_ibfk_1` FOREIGN KEY (`supplier_id`) REFERENCES `supplier` (`supplier_id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `purchase`
--
ALTER TABLE `purchase`
  ADD CONSTRAINT `purchase_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `purchase_detail`
--
ALTER TABLE `purchase_detail`
  ADD CONSTRAINT `purchase_detail_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `purchase_detail_ibfk_2` FOREIGN KEY (`purchase_id`) REFERENCES `purchase` (`purchase_id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `sales`
--
ALTER TABLE `sales`
  ADD CONSTRAINT `sales_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`);

--
-- Constraints for table `sales_detail`
--
ALTER TABLE `sales_detail`
  ADD CONSTRAINT `sales_detail_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`),
  ADD CONSTRAINT `sales_detail_ibfk_2` FOREIGN KEY (`sales_id`) REFERENCES `sales` (`sales_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
