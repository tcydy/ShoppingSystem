<script setup>
import {useRoute,useRouter} from "vue-router";
import request from "@/utils/request.js"
import {ref,onMounted,reactive} from 'vue'
import {Star,StarFilled} from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus'
import 'element-plus/dist/index.css'

const route = useRoute()
const router = useRouter()

const id = ref(route.query.id)

const img = ref('')

const imgList = ref([])

const user = ref({})
const goods = ref({})

const form=reactive({})
const getAccount=()=>{
  request.get('/web/userInfo').then(res=>{
    if(res.code==='200'&&res.data){
      Object.assign(form,res.data)
    }else{
      ElMessage.error(res.msg)
    }
  })
}
getAccount()

const loadGoods = ()=>{
    request.get('/goods/'+id.value).then(res=>{
        goods.value=res.data
        img.value = goods.value.img
        let arr = goods.value.imgList ? goods.value.imgList.split(',') : []
        arr.unshift(goods.value.img)
        // 过滤空项、纯空白字符
        imgList.value = arr.filter(item => item && item.trim())
        //console.log(imgList)
        request.get('/user/'+goods.value.userId).then(res=>{
            user.value = res.data
        })
    })
}

const changeImg = (item) =>{
    img.value=item
}

const collect = () => {
    if (goods.value.isCollected) {
        request.delete('/collect/' + id.value).then(res => {
            if (res.code === '200') {
                goods.value.isCollected = false
                ElMessage.success('取消收藏成功')
            } else {
                ElMessage.error(res.msg)
            }
        })
    } else {
        request.post('/collect', { itemId: id.value }).then(res => {
            if (res.code === '200') {
                goods.value.isCollected = true
                ElMessage.success('收藏成功')
            } else {
                ElMessage.error(res.msg)
            }
        })
    }
}

// 跳转到下单确认页
const toConfirm = () => {
  router.push({
    path: '/front/confirm',
    query: {
      id: id.value  // 把商品id带过去
    }
  })
}

// 跳转到聊天页面
const goToChat = (targetId) => {
  router.push({
    path: '/front/chat',
    query: { id: targetId }
  })
}

onMounted(() => {
    loadGoods()
    request.post('/goods/addView/' + id.value)

})

</script>

<template>

  <div style="width:80%;margin: 0 auto;min-height: 300px;padding:30px;background-color: #f4f4f4;">
    <el-card style="border-radius: 10px;">
        <div style="display: flex;gap:10px" @click="router.push('/front/user?id='+user.id)">
            <div>
                <AppAvatar :src="user.avatarUrl" :size="50"/>
            </div>
            <div>
                <div>
                    <span style="font-size: 20px;font-weight: bolder;">{{ user.nickname }}</span>
                </div>
                <div style="margin-top: 3px;">
                    <span style="font-size: 16px;">{{ goods.place }}</span>
                </div>
            </div>
        </div>
    </el-card>


    <div style="display: flex;gap:20px;margin-top:20px">
        <el-card style="border-radius: 10px;flex:3;">
            <div style="display:flex;gap:10px;">
                <div style="width:120px;padding:10px;">
                    <div v-for="item in imgList" style="height:100px;width:100px;margin-top:20px" @click="changeImg(item)">
                        <AppImage :src="item" alt="" style="width:100%;height:100%;object-fit:fill"/>
                    </div>
                </div>
                <div style="flex:1;height:100%">
                    <AppImage :src="img" alt="" style="width: 90%;height: 100%;object-fit: fill;border-radius: 10px;"/>
                </div>
            </div>
        </el-card>
        <el-card style="border-radius: 10px;flex:2;height:100%">
            <div style="display: flex;justify-content: space-between;">
                <div>
                    <span style="color: orangered;font-size: 40px;">￥</span>
                    <span style="color: orangered;font-size: 70px;">{{ goods.price }}</span>
                    <el-text style="font-size: 20px;margin-left: 10px;" tag="del">原价 ¥{{ goods.rePrice }}</el-text>
                </div>
                <div>
                    <el-tag  type="danger" style="font-size: 16px;">{{ goods.shipment }}</el-tag>
                </div>
            </div>
            <div style="margin-left: 80%;">
                <span style="color:grey;">{{ goods.num }}浏览</span>
            </div>

            <el-divider></el-divider>

            <h4>{{ goods.name }}</h4>

            <div v-html="goods.content"></div>

            <el-divider></el-divider>

            <div style="display: flex;gap: 50px;">
                <span>地区:</span>
                <span>{{ goods.place }}</span>
            </div>

            <el-divider></el-divider>

            <div style="display: flex;gap: 50px;">
                <span>成色:</span>
                <span>{{ goods.quality }}</span>
            </div>

            <el-divider></el-divider>

            <div>
                <div v-if="goods.status==='已售出'" style="font-weight: bolder;font-size:large;color:#ff4500;" >
                    卖掉了
                </div>
                <div v-if="form.id!==goods.userId" class="buttons" style="display:flex;gap: 10px;">
                    <button v-if="goods.status==='上架'" @click="goToChat(user.id)">
                        聊一聊
                    </button>
                    <button @click="toConfirm" v-if="goods.status==='上架'" >
                        立即购买
                    </button>
                    <button style="" @click="collect" v-if="goods.status==='上架'">
                        <el-icon v-if="goods.isCollected"><StarFilled/></el-icon>
                        <el-icon v-else><Star/></el-icon>
                        {{ goods.isCollected ?'已收藏':'收藏' }}
                    </button>
                </div>
                

            </div>

        </el-card>
    </div>


  </div>


</template>

<style scoped>
.buttons{
    button{
        font-size: 16px;
        height: 50px;
        min-width: 100px;
        text-align: center;
        border: none;
        border-radius: 5px;
    }
    button:hover{
        opacity: 0.8;
        background-color: rgb(255, 230, 24);
    }
}

</style>