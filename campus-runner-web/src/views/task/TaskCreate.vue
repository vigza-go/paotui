<template>
  <div class="task-create">
    <el-card>
      <template #header>
        <h2>发布任务</h2>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="任务类型" prop="categoryId">
          <el-radio-group v-model="form.categoryId">
            <el-radio-button v-for="cat in categories" :key="cat.id" :value="cat.id">
              {{ cat.name }}
            </el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="任务标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入任务标题" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="任务描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请详细描述任务内容" maxlength="500" show-word-limit />
        </el-form-item>

        <el-divider content-position="left">取件信息</el-divider>

        <el-form-item label="取件地址" prop="pickupAddress">
          <div class="address-input">
            <el-input v-model="form.pickupAddress" placeholder="请输入取件地址" />
            <el-button type="primary" plain @click="openMapPicker('pickup')">地图选点</el-button>
            <el-button type="info" plain @click="openAddressPicker('pickup')">常用地址</el-button>
          </div>
          <div v-if="form.pickupLatitude" class="coord-info">
            已选择位置：{{ form.pickupLatitude.toFixed(6) }}, {{ form.pickupLongitude.toFixed(6) }}
          </div>
        </el-form-item>

        <el-form-item label="联系电话" prop="pickupPhone">
          <el-input v-model="form.pickupPhone" placeholder="请输入取件联系电话" />
        </el-form-item>

        <el-form-item label="取件码">
          <el-input v-model="form.pickupCode" placeholder="如有取件码请填写" />
        </el-form-item>

        <el-divider content-position="left">送达信息</el-divider>

        <el-form-item label="送达地址" prop="deliveryAddress">
          <div class="address-input">
            <el-input v-model="form.deliveryAddress" placeholder="请输入送达地址" />
            <el-button type="primary" plain @click="openMapPicker('delivery')">地图选点</el-button>
            <el-button type="info" plain @click="openAddressPicker('delivery')">常用地址</el-button>
          </div>
          <div v-if="form.deliveryLatitude" class="coord-info">
            已选择位置：{{ form.deliveryLatitude.toFixed(6) }}, {{ form.deliveryLongitude.toFixed(6) }}
          </div>
        </el-form-item>

        <el-form-item label="收件人" prop="deliveryName">
          <el-input v-model="form.deliveryName" placeholder="请输入收件人姓名" />
        </el-form-item>

        <el-form-item label="收件电话" prop="deliveryPhone">
          <el-input v-model="form.deliveryPhone" placeholder="请输入收件人电话" />
        </el-form-item>

        <el-divider content-position="left">其他信息</el-divider>

        <el-form-item label="物品名称">
          <el-input v-model="form.itemName" placeholder="请输入物品名称" />
        </el-form-item>

        <el-form-item label="期望时间">
          <el-date-picker v-model="form.expectTime" type="datetime" placeholder="选择期望送达时间" />
        </el-form-item>

        <el-form-item label="赏金" prop="reward">
          <el-input-number v-model="form.reward" :min="1" :max="1000" :precision="2" />
          <span style="margin-left: 10px; color: #999">元</span>
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="其他需要说明的事项" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="handleSubmit">
            发布任务
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 地图选点对话框 -->
    <el-dialog v-model="mapDialogVisible" title="地图选点" width="800px" @closed="onMapDialogClosed">
      <div class="map-container">
        <div class="map-search">
          <el-input v-model="searchKeyword" placeholder="搜索地址" @keyup.enter="searchAddress">
            <template #append>
              <el-button :icon="Search" @click="searchAddress(1)" />
            </template>
          </el-input>
        </div>
        <div class="map-wrapper">
          <div id="map-container" class="map-canvas"></div>
          <div v-if="searchResults.length > 0" class="search-results">
            <div v-for="(result, index) in searchResults" :key="index" class="result-item" @click="selectSearchResult(result)">
              <div class="result-name">{{ result.name }}</div>
              <div class="result-address">{{ result.address }}</div>
            </div>
            <div class="search-pagination">
              <el-button :disabled="searchPageIndex <= 1" size="small" @click="searchPrevPage">上一页</el-button>
              <span class="page-info">{{ searchPageIndex }}/{{ Math.ceil(searchTotal / searchPageSize) || 1 }}</span>
              <el-button :disabled="searchPageIndex >= Math.ceil(searchTotal / searchPageSize)" size="small" @click="searchNextPage">下一页</el-button>
            </div>
          </div>
        </div>
        <div class="map-tip">
          <p>提示：</p>
          <ul>
            <li>在地图上点击可选择位置</li>
            <li>也可以搜索地址后选择</li>
          </ul>
        </div>
        <div v-if="selectedLocation" class="selected-info">
          已选择：{{ selectedLocation.address || '未知地址' }}
          <br>
          坐标：{{ selectedLocation.lat.toFixed(6) }}, {{ selectedLocation.lng.toFixed(6) }}
        </div>
      </div>
      <template #footer>
        <el-button @click="mapDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmLocation">确认</el-button>
      </template>
    </el-dialog>

    <!-- 常用地址选择对话框 -->
    <el-dialog v-model="addressDialogVisible" title="选择常用地址" width="500px">
      <div v-if="savedAddresses.length === 0" class="empty-tip">
        暂无常用地址，请先在个人中心添加
      </div>
      <div v-else class="address-list">
        <div
          v-for="addr in savedAddresses"
          :key="addr.id"
          class="address-item"
          :class="{ active: selectedAddressId === addr.id }"
          @click="selectAddress(addr)"
        >
          <div class="addr-tag">
            <el-tag size="small" type="info">{{ addr.tag }}</el-tag>
            <el-tag v-if="addr.isDefault" size="small" type="danger">默认</el-tag>
          </div>
          <div class="addr-detail">
            <div class="addr-name">{{ addr.name }} {{ addr.phone }}</div>
            <div class="addr-text">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.address }}</div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="addressDialogVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!selectedAddressId" @click="confirmAddress">确认选择</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { createTask } from '@/api/task'
import { getAddresses } from '@/api/address'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

// 地图相关
const mapDialogVisible = ref(false)
const mapInstance = ref(null)
const marker = ref(null)
const currentPickerType = ref(null) // 'pickup' or 'delivery'
const searchKeyword = ref('')
const searchResults = ref([])
const selectedLocation = ref(null)
const searchPageIndex =ref(1)
const searchPageSize = 10
const searchTotal = ref(0)

// 常用地址相关
const addressDialogVisible = ref(false)
const savedAddresses = ref([])
const selectedAddressId = ref(null)

// 高德地图 Web API Key（演示用）
const AMAP_KEY = '27748218afdbd19f76a56ccf01524a21'
const AMAP_SECURITY_CODE = '8dd9c6a805e3304c484c89fc69fc180c'

const form = reactive({
  categoryId: null,
  title: '',
  description: '',
  pickupAddress: '',
  pickupLongitude: null,
  pickupLatitude: null,
  pickupPhone: '',
  pickupCode: '',
  deliveryAddress: '',
  deliveryLongitude: null,
  deliveryLatitude: null,
  deliveryName: '',
  deliveryPhone: '',
  itemName: '',
  expectTime: null,
  reward: 5,
  remark: ''
})

const rules = {
  categoryId: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  pickupAddress: [{ required: true, message: '请输入取件地址', trigger: 'blur' }],
  pickupPhone: [{ required: true, message: '请输入取件联系电话', trigger: 'blur' }],
  deliveryAddress: [{ required: true, message: '请输入送达地址', trigger: 'blur' }],
  deliveryPhone: [{ required: true, message: '请输入收件人电话', trigger: 'blur' }],
  reward: [{ required: true, message: '请设置赏金', trigger: 'change' }]
}

const categories = ref([
  { id: 1, name: '代取快递' },
  { id: 2, name: '代买商品' },
  { id: 3, name: '代排队' },
  { id: 4, name: '代送物品' },
  { id: 5, name: '代打印' },
  { id: 6, name: '其他跑腿' }
])

const openMapPicker = (type) => {
  currentPickerType.value = type
  mapDialogVisible.value = true
  selectedLocation.value = null
  searchResults.value = []
  searchKeyword.value = ''

  nextTick(() => {
    initMap()
  })
}

const openAddressPicker = async (type) => {
  currentPickerType.value = type
  selectedAddressId.value = null
  try {
    const res = await getAddresses()
    savedAddresses.value = res.data || []
  } catch {
    savedAddresses.value = []
  }
  addressDialogVisible.value = true
}

const selectAddress = (addr) => {
  selectedAddressId.value = addr.id
}

const confirmAddress = () => {
  const addr = savedAddresses.value.find(a => a.id === selectedAddressId.value)
  if (!addr) return

  if (currentPickerType.value === 'pickup') {
    form.pickupAddress = addr.province + addr.city + addr.district + addr.address
    form.pickupLatitude = addr.latitude
    form.pickupLongitude = addr.longitude
    form.pickupPhone = addr.phone
  } else {
    form.deliveryAddress = addr.province + addr.city + addr.district + addr.address
    form.deliveryLatitude = addr.latitude
    form.deliveryLongitude = addr.longitude
    form.deliveryName = addr.name
    form.deliveryPhone = addr.phone
  }

  addressDialogVisible.value = false
}

const initMap = () => {
  // 检查是否已加载高德地图
  if (window.AMap) {
    createMapInstance()
    return
  }

  // 动态加载高德地图 SDK
  // 先设置安全密钥
  window._AMapSecurityConfig = {
    securityJsCode: AMAP_SECURITY_CODE
  }

  const mapScript = document.createElement('script')
  mapScript.src = `https://webapi.amap.com/maps?v=2.0&key=${AMAP_KEY}&plugin=AMap.Geocoder,AMap.PlaceSearch`
  mapScript.async = true
  mapScript.onload = () => {
    createMapInstance()
  }
  mapScript.onerror = () => {
    ElMessage.error('地图加载失败，请检查网络')
  }
  document.head.appendChild(mapScript)
}

const createMapInstance = () => {
  const container = document.getElementById('map-container')
  if (!container || mapInstance.value) return

  // 默认位置（北京大学附近作为示例）
  const defaultCenter = [ 110.416,25.311]

  mapInstance.value = new window.AMap.Map('map-container', {
    zoom: 15,
    center: defaultCenter,
    resizeEnable: true
  })

  // 添加点击事件
  mapInstance.value.on('click', (e) => {
    const lngLat = e.lnglat
    selectedLocation.value = {
      lat: lngLat.lat,
      lng: lngLat.lng,
      address: '正在获取地址...'
    }

    // 更新标记
    updateMarker(lngLat.lng, lngLat.lat)

    // 逆地理编码获取地址
    const geocoder = new window.AMap.Geocoder()
    geocoder.getAddress([lngLat.lng, lngLat.lat], (status, result) => {
      if (status === 'complete' && result.regeocode) {
        selectedLocation.value.address = result.regeocode.formattedAddress
      }
    })
  })
}

const updateMarker = (lng, lat) => {
  if (marker.value) {
    marker.value.setPosition([lng, lat])
  } else if (mapInstance.value) {
    marker.value = new window.AMap.Marker({
      position: [lng, lat],
      title: '选中的位置'
    })
    mapInstance.value.add(marker.value)
  }
}

const searchAddress = (pageIndex = 1) => {
  if (!searchKeyword.value || !window.AMap) return
  const actualPage = typeof pageIndex === 'number' ? pageIndex : 1;
  searchPageIndex.value = actualPage

  const placeSearch = new window.AMap.PlaceSearch({
    pageSize: searchPageSize,
    pageIndex: actualPage,
    city: '全国'
  })

  placeSearch.search(searchKeyword.value, (status, result) => {
    if (status === 'complete' && result.poiList) {
      searchResults.value = result.poiList.pois.map(poi => ({
        name: poi.name,
        address: poi.address,
        lat: poi.location.lat,
        lng: poi.location.lng
      }))
      searchTotal.value = parseInt(result.poiList.count) || 0
    } else {
      searchResults.value = []
      searchTotal.value = 0
    }
  })
}

const searchPrevPage = () => {
  if (searchPageIndex.value > 1) {
    searchAddress(searchPageIndex.value - 1)
  }
}

const searchNextPage = () => {
  const totalPages = Math.ceil(searchTotal.value / searchPageSize)
  if (searchPageIndex.value < totalPages) {
    searchAddress(searchPageIndex.value + 1)
  }
}

const selectSearchResult = (result) => {
  selectedLocation.value = {
    lat: result.lat,
    lng: result.lng,
    address: `${result.name} (${result.address})`
  }

  // 更新地图中心
  if (mapInstance.value) {
    mapInstance.value.setCenter([result.lng, result.lat])
    updateMarker(result.lng, result.lat)
  }

  searchResults.value = []
}

const confirmLocation = () => {
  if (!selectedLocation.value) {
    ElMessage.warning('请先在地图上选择位置')
    return
  }

  if (currentPickerType.value === 'pickup') {
    form.pickupAddress = selectedLocation.value.address || '未知地址'
    form.pickupLongitude = selectedLocation.value.lng
    form.pickupLatitude = selectedLocation.value.lat
  } else {
    form.deliveryAddress = selectedLocation.value.address || '未知地址'
    form.deliveryLongitude = selectedLocation.value.lng
    form.deliveryLatitude = selectedLocation.value.lat
  }

  mapDialogVisible.value = false
}

const onMapDialogClosed = () => {
  // 清理地图实例
  if (mapInstance.value) {
    mapInstance.value.destroy()
    mapInstance.value = null
    marker.value = null
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()

  loading.value = true
  try {
    const res = await createTask(form)
    ElMessage.success('任务发布成功')
    router.push(`/task/${res.data}`)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  // 组件挂载时不需要做什么
})
</script>

<style lang="scss" scoped>
.task-create {
  max-width: 800px;
  margin: 0 auto;

  h2 {
    margin: 0;
    color: #333;
  }
}

.address-input {
  display: flex;
  gap: 8px;

  .el-input {
    flex: 1;
  }
}

.coord-info {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.map-container {
  .map-search {
    margin-bottom: 12px;
  }

  .map-wrapper {
    position: relative;
    height: 400px;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    overflow: hidden;
  }

  .map-canvas {
    width: 100%;
    height: 100%;
  }

  .search-results {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    max-height: 200px;
    background: white;
    overflow-y: auto;
    z-index: 10;
    border-bottom: 1px solid #e4e7ed;

    .result-item {
      padding: 10px 12px;
      cursor: pointer;
      border-bottom: 1px solid #f0f0f0;

      &:hover {
        background: #f5f7fa;
      }

      &:last-child {
        border-bottom: none;
      }

      .result-name {
        font-size: 14px;
        color: #303133;
        margin-bottom: 4px;
      }

      .result-address {
        font-size: 12px;
        color: #909399;
      }
    }

    .search-pagination {
      display: flex;
      justify-content: center;
      align-items: center;
      padding: 10px;
      gap: 12px;
      border-top: 1px solid #e4e7ed;

      .page-info {
        font-size: 12px;
        color: #606266;
      }
    }
  }

  .map-tip {
    margin-top: 12px;
    padding: 8px 12px;
    background: #f4f4f5;
    border-radius: 4px;
    font-size: 12px;
    color: #909399;

    p {
      margin: 0 0 4px;
    }

    ul {
      margin: 0;
      padding-left: 20px;
    }
  }

  .selected-info {
    margin-top: 12px;
    padding: 10px 12px;
    background: #ecf5ff;
    border-radius: 4px;
    font-size: 13px;
    color: #409eff;
  }
}

.empty-tip {
  text-align: center;
  color: #909399;
  padding: 40px 0;
}

.address-list {
  max-height: 400px;
  overflow-y: auto;

  .address-item {
    display: flex;
    flex-direction: column;
    gap: 6px;
    padding: 12px;
    border: 1px solid #ebeef5;
    border-radius: 4px;
    margin-bottom: 10px;
    cursor: pointer;
    transition: all 0.2s;

    &:hover {
      border-color: #409eff;
      background: #f0f7ff;
    }

    &.active {
      border-color: #409eff;
      background: #ecf5ff;
    }

    .addr-tag {
      display: flex;
      gap: 6px;
    }

    .addr-detail {
      .addr-name {
        font-size: 14px;
        font-weight: 500;
        color: #303133;
      }

      .addr-text {
        font-size: 13px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }
}
</style>
