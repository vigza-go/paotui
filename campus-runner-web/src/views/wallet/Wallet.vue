<template>
  <div class="wallet">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="balance-card">
          <div class="balance-info">
            <div class="label">账户余额</div>
            <div class="amount">¥{{ wallet.balance || '0.00' }}</div>
          </div>
          <el-divider />
          <div class="stats">
            <div class="stat-item">
              <span class="label">累计收入</span>
              <span class="value">¥{{ wallet.totalIncome || '0.00' }}</span>
            </div>
            <div class="stat-item">
              <span class="label">累计提现</span>
              <span class="value">¥{{ wallet.totalWithdraw || '0.00' }}</span>
            </div>
          </div>
          <el-button type="primary" size="large" style="width: 100%; margin-top: 20px" @click="showWithdraw = true">
            提现
          </el-button>
          <el-button type="success" size="large" style="width: 100%; margin-top: 10px" @click="showRecharge = true">
            充值
          </el-button>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>交易记录</span>
          </template>
          
          <el-table :data="transactions" v-loading="loading">
            <el-table-column prop="transactionNo" label="交易号" width="180" />
            <el-table-column prop="typeDesc" label="类型" width="100" />
            <el-table-column prop="amount" label="金额" width="120">
              <template #default="{ row }">
                <span :style="{ color: [1, 3, 5].includes(row.type) ? '#67c23a' : '#f56c6c' }">
                  {{ [1, 3, 5].includes(row.type) ? '+' : '-' }}¥{{ row.amount }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'warning'">
                  {{ row.status === 1 ? '成功' : '处理中' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="150" />
            <el-table-column prop="createTime" label="时间" width="180" />
          </el-table>
          
          <div class="pagination">
            <el-pagination
              v-model:current-page="pageNum"
              v-model:page-size="pageSize"
              :total="total"
              layout="total, prev, pager, next"
              @current-change="loadTransactions"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog v-model="showWithdraw" title="申请提现" width="500px">
      <el-form :model="withdrawForm" label-width="100px">
        <el-form-item label="提现金额">
          <el-input-number v-model="withdrawForm.amount" :min="10" :max="wallet.balance" :precision="2" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="withdrawForm.realName" />
        </el-form-item>
        <el-form-item label="提现方式">
          <el-radio-group v-model="withdrawForm.accountType">
            <el-radio :value="1">微信</el-radio>
            <el-radio :value="2">支付宝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="账号">
          <el-input v-model="withdrawForm.accountNo" placeholder="请输入微信/支付宝账号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showWithdraw = false">取消</el-button>
        <el-button type="primary" @click="handleWithdraw">确认提现</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showRecharge" title="充值" width="500px">
      <el-form :model="rechargeForm" label-width="100px">
        <el-form-item label="充值金额">
          <el-input-number v-model="rechargeForm.amount" :min="1" :max="10000" :precision="2" />
        </el-form-item>
        <el-form-item label="支付方式">
          <el-radio-group v-model="rechargeForm.payType">
            <el-radio :value="1">微信支付</el-radio>
            <el-radio :value="2">支付宝</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRecharge = false">取消</el-button>
        <el-button type="primary" @click="handleRecharge">确认充值</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getWalletInfo, getTransactionRecords, applyWithdraw, recharge } from '@/api/wallet'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const showWithdraw = ref(false)
const showRecharge = ref(false)
const wallet = ref({})
const transactions = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const withdrawForm = reactive({
  amount: 10,
  realName: '',
  accountType: 1,
  accountNo: ''
})

const rechargeForm = reactive({
  amount: 10,
  payType: 1
})

const loadWallet = async () => {
  const res = await getWalletInfo()
  wallet.value = res.data
}

const loadTransactions = async () => {
  loading.value = true
  try {
    const res = await getTransactionRecords({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    transactions.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const handleWithdraw = async () => {
  if (!withdrawForm.realName || !withdrawForm.accountNo) {
    ElMessage.warning('请填写完整信息')
    return
  }
  await applyWithdraw(withdrawForm)
  ElMessage.success('提现申请已提交')
  showWithdraw.value = false
  loadWallet()
  loadTransactions()
}

const handleRecharge = async () => {
  const payChannelMap = { 1: 'WECHAT', 2: 'ALIPAY' }
  const payChannel = payChannelMap[rechargeForm.payType] || 'WECHAT'
  try {
    await recharge(rechargeForm.amount, payChannel)
    ElMessage.success('充值成功')
    showRecharge.value = false
    loadWallet()
    loadTransactions()
  } catch (e) {
    // 错误已由 request 拦截器展示
  }
}

onMounted(() => {
  loadWallet()
  loadTransactions()
})
</script>

<style lang="scss" scoped>
.wallet {
  .balance-card {
    .balance-info {
      text-align: center;
      padding: 20px 0;
      
      .label {
        color: #999;
        margin-bottom: 10px;
      }
      
      .amount {
        font-size: 36px;
        font-weight: bold;
        color: #409eff;
      }
    }
    
    .stats {
      display: flex;
      justify-content: space-around;
      
      .stat-item {
        text-align: center;
        
        .label {
          display: block;
          color: #999;
          font-size: 12px;
        }
        
        .value {
          font-size: 18px;
          font-weight: bold;
          color: #333;
        }
      }
    }
  }
  
  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}
</style>
