<template>
  <div class="app-container">
    <el-row :gutter="20">
      <!-- 左侧分类树 -->
      <el-col :span="6">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>分类树</span>
              <el-button type="primary" icon="Plus" @click="handleAdd" v-hasPermi="['ecom:category:add']" />
            </div>
          </template>
          <el-tree
            :data="categoryTree"
            :props="{ label: 'name', children: 'children' }"
            :expand-on-click-node="false"
            node-key="categoryId"
            ref="treeRef"
            @node-click="handleNodeClick"
          >
            <template #default="{ node, data }">
              <span class="tree-node">
                <el-icon v-if="data.icon"><component :is="data.icon" /></el-icon>
                <span>{{ node.label }}</span>
              </span>
            </template>
          </el-tree>
        </el-card>
      </el-col>

      <!-- 右侧子分类列表 -->
      <el-col :span="18">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>子分类列表</span>
              <el-button
                type="success"
                icon="Plus"
                @click="handleAdd(currentNode)"
                v-hasPermi="['ecom:category:add']"
              >
                新增子分类
              </el-button>
            </div>
          </template>
          <el-table :data="childrenList" v-loading="loading">
            <el-table-column label="分类 ID" prop="categoryId" width="100" />
            <el-table-column label="分类名称" prop="name" :show-overflow-tooltip="true" />
            <el-table-column label="图标" prop="icon" width="100">
              <template #default="scope">
                <el-icon v-if="scope.row.icon" size="20">
                  <component :is="scope.row.icon" />
                </el-icon>
              </template>
            </el-table-column>
            <el-table-column label="排序" prop="sort" width="100" />
            <el-table-column label="状态" prop="status" width="100">
              <template #default="scope">
                <el-switch
                  v-model="scope.row.status"
                  active-value="1"
                  inactive-value="0"
                  @change="handleStatusChange(scope.row)"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" width="200" class-name="small-padding fixed-width">
              <template #default="scope">
                <el-button
                  type="primary"
                  link
                  icon="Edit"
                  @click="handleUpdate(scope.row)"
                  v-hasPermi="['ecom:category:edit']"
                >
                  修改
                </el-button>
                <el-button
                  type="danger"
                  link
                  icon="Delete"
                  @click="handleDelete(scope.row)"
                  v-hasPermi="['ecom:category:remove']"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 添加/修改对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="categoryRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类图标">
          <el-select v-model="form.icon" placeholder="请选择图标" style="width: 100%">
            <el-option label="无图标" value="" />
            <el-option label="手机" value="cellphone" />
            <el-option label="电脑" value="computer" />
            <el-option label="相机" value="camera" />
            <el-option label="衣服" value="shirt" />
            <el-option label="鞋子" value="shoes" />
            <el-option label="购物车" value="cart-filled" />
            <el-option label="食品" value="food" />
            <el-option label="家居" value="house" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="CategoryList">
import { listCategory, getCategory, addCategory, updateCategory, delCategory } from "@/api/ecommerce/category"

const { proxy } = getCurrentInstance()

const categoryTree = ref([])
const childrenList = ref([])
const open = ref(false)
const loading = ref(true)
const title = ref("")
const currentNode = ref(null)

const data = reactive({
  form: {},
  rules: {
    name: [{ required: true, message: "分类名称不能为空", trigger: "blur" }],
    sort: [{ required: true, message: "排序不能为空", trigger: "blur" }]
  }
})

const { form, rules } = toRefs(data)

/** 查询分类列表 */
function getCategoryList() {
  loading.value = true
  listCategory().then(response => {
    categoryTree.value = response.data
    loading.value = false
  })
}

/** 树节点点击事件 */
function handleNodeClick(node) {
  currentNode.value = node
  loading.value = true
  listCategory({ parentId: node.categoryId }).then(response => {
    childrenList.value = response.data
    loading.value = false
  })
}

/** 新增按钮操作 */
function handleAdd(row) {
  reset()
  if (row) {
    form.value.parentId = row.categoryId
    title.value = "添加子分类"
  } else {
    form.value.parentId = 0
    title.value = "添加根分类"
  }
  open.value = true
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  getCategory(row.categoryId).then(response => {
    form.value = response.data
    open.value = true
    title.value = "修改分类"
  })
}

/** 删除按钮操作 */
function handleDelete(row) {
  proxy.confirm(`确认要删除该分类吗？`).then(() => {
    return delCategory(row.categoryId)
  }).then(() => {
    handleNodeClick(currentNode.value)
    proxy.msgSuccess("删除成功")
  }).catch(() => {})
}

/** 状态切换 */
function handleStatusChange(row) {
  updateCategory(row).then(() => {
    proxy.msgSuccess("修改成功")
  }).catch(() => {
    row.status = row.status === 1 ? 0 : 1
  })
}

/** 取消 */
function cancel() {
  open.value = false
  reset()
}

/** 重置 */
function reset() {
  form.value = {
    categoryId: null,
    parentId: 0,
    name: null,
    icon: null,
    sort: 0,
    status: 1
  }
  proxy.resetForm("categoryRef")
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["categoryRef"].validate(valid => {
    if (valid) {
      if (form.value.categoryId != null) {
        updateCategory(form.value).then(response => {
          proxy.msgSuccess("修改成功")
          open.value = false
          handleNodeClick(currentNode.value)
        })
      } else {
        addCategory(form.value).then(response => {
          proxy.msgSuccess("新增成功")
          open.value = false
          getCategoryList()
        })
      }
    }
  })
}

getCategoryList()
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 5px;
}
</style>
