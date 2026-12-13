// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

/**
 * @title DairyTraceabilitySystem
 * @dev 乳制品全生命周期溯源合约
 */
contract DairyTraceability {

    // --- 角色定义 ---
    address public admin;
    
    mapping(address => bool) public isRancher;    // 牧场人员
    mapping(address => bool) public isFactory;    // 加工厂人员
    mapping(address => bool) public isLogistics;  // 物流商人员
    mapping(address => bool) public isRetailer;   // 销售商人员
    
    // --- 枚举定义 ---
    enum MilkStatus { Pending, Passed, Failed } // 原奶状态
    enum ComplaintStatus { Pending, Processing, Resolved } // 投诉状态

    // --- 数据结构 ---

    // 1. 牧场阶段数据
    struct RanchData {
        string cowId;           // 奶牛编号
        uint256 milkingTime;    // 挤奶时间
        string testData;        // 原奶检测数据(JSON字符串或IPFS哈希)
        bool qualityPass;       // 质检是否合格
        address operator;       // 操作人
    }

    // 2. 牧场运输数据
    struct TransportData {
        int256 temperature;     // 冷链温度 (单位: 摄氏度)
        string vehicleInfo;     // 车辆信息
        bool tempWarning;       // 温度是否异常
        address operator;
    }

    // 3. 加工厂数据
    struct FactoryData {
        string additives;       // 添加剂使用情况
        string batchNumber;     // 生产批次号
        string microbiometrics; // 微生物指标
        string nutrition;       // 营养成分
        uint256 processTime;    // 加工时间
        address operator;
    }

    // 4. 物流仓储与配送数据
    struct LogisticsData {
        int256 warehouseTemp;   // 仓内温度
        uint256 humidity;       // 湿度
        string receiverInfo;    // 签收人信息
        string geoLocation;     // 地理信息 (Lat, Long)
        uint256 updateTime;
        address operator;
    }

    // 5. 销售数据
    struct RetailData {
        string shelfLocation;   // 货架位置
        string promotionInfo;   // 促销活动
        uint256 listTime;
        address operator;
    }

    // 6. 投诉数据
    struct Complaint {
        uint256 id;
        uint256 traceId;
        address consumer;
        string content;
        ComplaintStatus status;
        uint256 timestamp;
    }

    // 主溯源对象
    struct TraceProduct {
        uint256 traceId;
        RanchData ranchInfo;
        TransportData transportInfo;
        FactoryData factoryInfo;
        LogisticsData logisticsInfo;
        RetailData retailInfo;
        MilkStatus currentStatus; // 总体状态
        bool exists;
    }

    // --- 存储 ---
    mapping(uint256 => TraceProduct) public products; // traceId => Product
    mapping(uint256 => Complaint[]) public productComplaints; // traceId => Complaints List
    
    // --- 事件 ---
    event MilkSourceRegistered(uint256 indexed traceId, address indexed rancher, bool passed);
    event TransportRecorded(uint256 indexed traceId, int256 temperature, bool warning);
    event ProcessingCompleted(uint256 indexed traceId, string batchNumber);
    event LogisticsUpdated(uint256 indexed traceId, string location);
    event RetailInfoAdded(uint256 indexed traceId, string shelf);
    event ComplaintFiled(uint256 indexed traceId, uint256 complaintId, address consumer);
    event ComplaintStatusChanged(uint256 indexed traceId, uint256 complaintId, ComplaintStatus status);
    event TemperatureAlarm(uint256 indexed traceId, string stage, int256 temperature); // 异常预警

    // --- 权限修饰符 ---
    modifier onlyAdmin() {
        require(msg.sender == admin, "Caller is not admin");
        _;
    }
    modifier onlyRancher() {
        require(isRancher[msg.sender] || msg.sender == admin, "Caller is not rancher");
        _;
    }
    modifier onlyFactory() {
        require(isFactory[msg.sender] || msg.sender == admin, "Caller is not factory");
        _;
    }
    modifier onlyLogistics() {
        require(isLogistics[msg.sender] || msg.sender == admin, "Caller is not logistics");
        _;
    }
    modifier onlyRetailer() {
        require(isRetailer[msg.sender] || msg.sender == admin, "Caller is not retailer");
        _;
    }

    constructor() {
        admin = msg.sender;
    }

    // --- 角色管理功能 (管理员) ---
    function setRole(address _user, string memory _role, bool _status) public onlyAdmin {
        bytes32 roleHash = keccak256(abi.encodePacked(_role));
        if (roleHash == keccak256(abi.encodePacked("RANCHER"))) isRancher[_user] = _status;
        else if (roleHash == keccak256(abi.encodePacked("FACTORY"))) isFactory[_user] = _status;
        else if (roleHash == keccak256(abi.encodePacked("LOGISTICS"))) isLogistics[_user] = _status;
        else if (roleHash == keccak256(abi.encodePacked("RETAILER"))) isRetailer[_user] = _status;
    }

    // --- 3. 牧场页面功能 ---

    // 奶源登记 (生成溯源码)
    function registerMilkSource(
        string memory _cowId, 
        string memory _testData, 
        bool _qualityPass
    ) public onlyRancher returns (uint256) {
        require(bytes(_cowId).length > 0, "Cow ID required");
        require(bytes(_testData).length > 0, "Test data required");

        // 生成唯一溯源码：哈希(时间戳 + 发送者 + 奶牛ID)
        uint256 traceId = uint256(keccak256(abi.encodePacked(block.timestamp, msg.sender, _cowId)));
        
        TraceProduct storage p = products[traceId];
        p.traceId = traceId;
        p.ranchInfo = RanchData({
            cowId: _cowId,
            milkingTime: block.timestamp,
            testData: _testData,
            qualityPass: _qualityPass,
            operator: msg.sender
        });
        p.exists = true;

        // 异常处理：检测不合格自动标记
        if (_qualityPass) {
            p.currentStatus = MilkStatus.Passed;
        } else {
            p.currentStatus = MilkStatus.Failed;
        }

        emit MilkSourceRegistered(traceId, msg.sender, _qualityPass);
        return traceId;
    }

    // 运输批次记录
    function recordTransport(
        uint256 _traceId, 
        int256 _temp, 
        string memory _vehicleInfo
    ) public onlyRancher {
        require(products[_traceId].exists, "Product not found");
        
        bool warning = false;
        // 异常处理：温度预警 (假设标准是 0-4度)
        if (_temp < 0 || _temp > 4) {
            warning = true;
            emit TemperatureAlarm(_traceId, "RanchTransport", _temp);
        }

        products[_traceId].transportInfo = TransportData({
            temperature: _temp,
            vehicleInfo: _vehicleInfo,
            tempWarning: warning,
            operator: msg.sender
        });

        emit TransportRecorded(_traceId, _temp, warning);
    }

    // --- 4. 加工厂页面功能 ---

    function recordProcessing(
        uint256 _traceId,
        string memory _additives,
        string memory _batchNumber,
        string memory _microbes,
        string memory _nutrition
    ) public onlyFactory {
        require(products[_traceId].exists, "Product not found");
        // 异常处理：如果原奶检测不合格，禁止加工
        require(products[_traceId].currentStatus == MilkStatus.Passed, "Milk source failed QC, processing blocked");

        products[_traceId].factoryInfo = FactoryData({
            additives: _additives,
            batchNumber: _batchNumber,
            microbiometrics: _microbes,
            nutrition: _nutrition,
            processTime: block.timestamp,
            operator: msg.sender
        });

        emit ProcessingCompleted(_traceId, _batchNumber);
    }

    // --- 5. 物流商页面功能 ---

    function updateLogistics(
        uint256 _traceId,
        int256 _warehouseTemp,
        uint256 _humidity,
        string memory _receiver,
        string memory _geo
    ) public onlyLogistics {
        require(products[_traceId].exists, "Product not found");

        // 仓储环境监测
        if (_warehouseTemp > 10) { // 假设仓储不能超过10度
            emit TemperatureAlarm(_traceId, "Warehouse", _warehouseTemp);
        }

        products[_traceId].logisticsInfo = LogisticsData({
            warehouseTemp: _warehouseTemp,
            humidity: _humidity,
            receiverInfo: _receiver,
            geoLocation: _geo,
            updateTime: block.timestamp,
            operator: msg.sender
        });

        emit LogisticsUpdated(_traceId, _geo);
    }

    // --- 6. 销售页面功能 ---

    function addRetailInfo(
        uint256 _traceId,
        string memory _shelf,
        string memory _promo
    ) public onlyRetailer {
        require(products[_traceId].exists, "Product not found");

        products[_traceId].retailInfo = RetailData({
            shelfLocation: _shelf,
            promotionInfo: _promo,
            listTime: block.timestamp,
            operator: msg.sender
        });

        emit RetailInfoAdded(_traceId, _shelf);
    }

    // --- 7. 消费者页面功能 ---

    // 溯源查询 (任何人/消费者可调用)
    function getProductTrace(uint256 _traceId) public view returns (
        RanchData memory,
        FactoryData memory,
        LogisticsData memory,
        RetailData memory,
        MilkStatus
    ) {
        require(products[_traceId].exists, "Product not found");
        TraceProduct storage p = products[_traceId];
        return (p.ranchInfo, p.factoryInfo, p.logisticsInfo, p.retailInfo, p.currentStatus);
    }

    // 提交投诉
    function fileComplaint(uint256 _traceId, string memory _content) public {
        require(products[_traceId].exists, "Product not found");
        
        Complaint memory newComplaint = Complaint({
            id: productComplaints[_traceId].length,
            traceId: _traceId,
            consumer: msg.sender,
            content: _content,
            status: ComplaintStatus.Pending,
            timestamp: block.timestamp
        });

        productComplaints[_traceId].push(newComplaint);
        emit ComplaintFiled(_traceId, newComplaint.id, msg.sender);
    }

    // --- 管理员功能补充 ---

    // 更新投诉状态 (异常处理跟踪)
    function updateComplaintStatus(uint256 _traceId, uint256 _complaintId, ComplaintStatus _status) public onlyAdmin {
        require(_complaintId < productComplaints[_traceId].length, "Complaint not found");
        productComplaints[_traceId][_complaintId].status = _status;
        emit ComplaintStatusChanged(_traceId, _complaintId, _status);
    }
}