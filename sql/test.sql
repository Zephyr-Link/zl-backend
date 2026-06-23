-- MySQL dump 10.13  Distrib 8.0.36, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: zl-basic
-- ------------------------------------------------------
-- Server version	8.0.36

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `tp_machine`
--

DROP TABLE IF EXISTS `tp_machine`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tp_machine` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '序号',
  `category` varchar(255) NOT NULL COMMENT '设备类别',
  `name` varchar(255) NOT NULL COMMENT '设备名称',
  `emission_factor` decimal(10,4) DEFAULT NULL COMMENT '排放因子',
  `fuel_type` varchar(255) DEFAULT NULL COMMENT '燃料类型',
  `fuel_consumption` decimal(10,4) DEFAULT NULL COMMENT '燃料消耗量',
  `working_hours` decimal(10,4) DEFAULT NULL COMMENT '工作时长',
  `emission_calculation` varchar(255) DEFAULT NULL COMMENT '排放计算方法',
  PRIMARY KEY (`id`),
  KEY `tp_machine_category_index` (`category`),
  KEY `tp_machine_name_index` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='机械设备表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tp_machine`
--

LOCK TABLES `tp_machine` WRITE;
/*!40000 ALTER TABLE `tp_machine` DISABLE KEYS */;
/*!40000 ALTER TABLE `tp_machine` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tp_machine_3d_model`
--

DROP TABLE IF EXISTS `tp_machine_3d_model`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tp_machine_3d_model` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `machine_id` bigint NOT NULL COMMENT '关联设备表tp_machine主键id',
  `file_md5` varchar(64) NOT NULL COMMENT 'GLB文件全局MD5（分片上传唯一标识）',
  `file_name` varchar(512) NOT NULL COMMENT '原始文件名',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小(字节)',
  `file_path` varchar(1024) DEFAULT NULL COMMENT 'MinIO内部对象路径',
  `preview_url` varchar(1024) DEFAULT NULL COMMENT '临时预览预签名地址',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `remark` varchar(1000) DEFAULT NULL COMMENT '备注',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态 0正常 1停用',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_machine_id` (`machine_id`),
  UNIQUE KEY `uk_file_md5` (`file_md5`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='设备3D GLB模型关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tp_machine_3d_model`
--

LOCK TABLES `tp_machine_3d_model` WRITE;
/*!40000 ALTER TABLE `tp_machine_3d_model` DISABLE KEYS */;
INSERT INTO `tp_machine_3d_model` VALUES (7,1,'af9e29a4b4c7f761768b2b56d5d2a093','Entrance.glb',1118924,'a/f/af9e29a4b4c7f761768b2b56d5d2a093/af9e29a4b4c7f761768b2b56d5d2a093.glb',NULL,'2026-06-23 22:01:27','2026-06-23 22:01:27',NULL,NULL,NULL,0);
/*!40000 ALTER TABLE `tp_machine_3d_model` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-23 22:30:33
