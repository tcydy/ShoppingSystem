<script setup>

import request from "@/utils/request.js";
import {useRouter} from "vue-router";
import {reactive,ref} from "vue";
import {User, Lock, Key, DataAnalysis} from '@element-plus/icons-vue'
import {ElMessage} from "element-plus";
import {projectName} from "../../config/config.default.js";

//路由实例
const router=useRouter()
const userFromInst=ref(null)

//角色选项
const roleOptions=[
    //系统角色
  {label:'普通用户' ,value:'ROLE_USER'},
  {label:'管理员',value:'ROLE_ADMIN'},

]

//登录表单
const account=reactive({
  username:'',
  password:'',
  role:'ROLE_USER'//默认选择普通用户
})

//是否同意
const isAllow=ref(true)

//表单验证规则
const rules={
  username:[
    {required:true,message:'请输入用户名',trigger:'blur'},
    {min:3,max:10,message: '长度在3到10个字符',trigger: 'blur'}
  ],
  password:[
    {required:true,message:'请输入密码',trigger:'blur'},
    {min:1,max:20,message:'长度在1到20个字符',trigger:'blur'}
  ],
  role:[
    {required:true,message:'请选择角色',trigger:'change'}
  ]
}

//登录方法
const login =()=>
{
  //表单校验合法
  userFromInst.value.validate((valid)=>
  {//如果合法
    if(valid)
    {
      request.post('/web/login',account).then((res)=>
      {
        if(res.code==='200')
        {
          localStorage.setItem('account',JSON.stringify(res.data))
          if(res.data.role==='ROLE_ADMIN')
          {
            router.push('/back/home')
          }else {
            router.push('/front/home')
          }
          ElMessage.success('登录成功')
        }
        else {
          ElMessage.error(res.msg||'出错啦')
        }
      })
    }
  })
}


</script>


<template>
  <div class="login-container">
    <div class="background-shapes">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
      <div class="shape shape-4"></div>
    </div>

    <div class="login-content">
      <div class="login-left">
        <div class="brand-logo">
          <div class="logo-circle">
            <AppImage src="../../config/Logo.svg"alt="Logo" class="logo-image" />
          </div>
          <h2 class ="brand-name">{{projectName}}</h2>
        </div>
        <div class="login-features">
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon><User/></el-icon>
            </div>
            <div class="feature-text">
              <h3>用户管理</h3>
              <p>全面的用户权限管理系统</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon><Lock/></el-icon>
            </div>
            <div class="feature-text">
              <h3>安全可靠</h3>
              <p>多重安全防护，数据无忧</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon><data-analysis/></el-icon>
            </div>
            <div class="feature-text">
              <h3>数据融合</h3>
              <p>多方位数据存储功能融合</p>
            </div>
          </div>
        </div>
        <div class="login-footer">
          <p>{{new Date().getFullYear()}}{{projectName}}. 保留所有权利</p>
        </div>
      </div>

      <div class="login-right">
        <div class="login-form-container">
          <h1 class="login-title">欢迎回来</h1>
          <p class="login-subtitle">请登录您的账号继续访问</p>

          <el-form :model="account":rules="rules" ref="userFromInst" class="login-form" @keydown-enter="login">
            <el-form-item prop="username">
              <el-input
                placeholder="请输入用户名"
                size="large"
                :prefix-icon="User"
                v-model="account.username">
              </el-input>
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                size="large"
                :prefix-icon="Lock"
                show-password
                placeholder="请输入密码"
                v-model="account.password">
              </el-input>
            </el-form-item>

            <el-form-item prop="role">
              <el-select
                v-model="account.role"
                placeholder="请选择角色"
                size="large"
                style="width:100%">
                <el-option
                  v-for="item in roleOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value">
                </el-option>
              </el-select>
            </el-form-item>

            <el-form-item>
              <el-checkbox v-model="isAllow" class="allow-warp">
                我已阅读并同意 <a href="#" class="link">《隐私政策》</a>和<a href="#" class="link">《服务条款》</a>
              </el-checkbox>
            </el-form-item>

            <el-form-item>
              <el-button
                class="login-button"
                type="primary"
                size="large"
                :disabled="!isAllow"
                @click="login">
                登录
              </el-button>
            </el-form-item>

            <div class="register-link">
              还没有账号？<a @click="router.push('/register')" class="link">立即注册</a>
            </div>
          </el-form>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.login-container{
  width:100%;
  height:100vh;
  display:flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg,#f0f4f8 0%,#d7e3f3 100%);
  position: relative;
  overflow: hidden;
}
.background-shapes{
  position: absolute;
  width:100%;
  height: 100%;
  z-index: 0;
  .shape{
    position: absolute;
    border-radius: 50%;

    &-1{
     width: 300px;
      height: 300px;
      background: linear-gradient(45deg, rgba(64, 132, 217, 0.1) 0%, rgba(64, 132, 217, 0.05) 100%);
      top: -100px;
      left:-100px;
    }
    &-2 {
      width: 200px;
      height: 200px;
      background: linear-gradient(45deg, rgba(126, 87, 194, 0.1) 0%, rgba(126, 87, 194, 0.05) 100%);
      bottom: -50px;
      right: 10%;
    }

    &-3 {
      width: 150px;
      height: 150px;
      background: linear-gradient(45deg, rgba(66, 165, 245, 0.1) 0%, rgba(66, 165, 245, 0.05) 100%);
      top: 20%;
      right: -50px;
    }

    &-4 {
      width: 250px;
      height: 250px;
      background: linear-gradient(45deg, rgba(239, 83, 80, 0.08) 0%, rgba(239, 83, 80, 0.04) 100%);
      bottom: 10%;
      left: 10%;
    }
  }
}

.login-content{
  width:1000px;
  height:600px;
  display:flex;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 20px 20px rgba(0,0,0,0.1);
  position: relative;
  z-index: 1;
  background: rgba(255,255,255,0.9);
  backdrop-filter: blur(10px);
  border:1px solid rgba(255,255,255,0.5);
}
.login-left{
  width:40%;
  /* 低饱和奶黄渐变保留，轻微降低饱和度适配紫色搭配 */
  background:linear-gradient(135deg,#fff299 0%,#ebdd77 100%);
  padding:40px;
  display: flex;
  flex-direction: column;
  position:relative;
  overflow: hidden;
}
.brand-logo{
  display: flex;
  align-items: center;
  margin-bottom: 60px;
  position:relative;
  z-index: 1;
  
  .brand-name{
    color: #4a2c70;
  }

  .logo-circle{
    width:50px;
    height: 50px;
    border-radius: 50%;
    /* 替换纯黑为深紫色，黄紫主题搭配 */
    background-color: #6b42a8;
    margin-right: 12px;
    box-shadow: 0 4px 10px rgba(107, 66, 168, 0.2);
    position: relative;

    .logo-image{
      width: 40px;
      height: 40px;
      object-fit: contain;
      position: absolute;
      top:50%;
      left:50%;
      transform: translate(-50%,-50%);
      color: white
    }

  }

  .brand-name{
    font-size: 20px;
    font-weight: 600;
  }
}

.login-features{
  flex:1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position:relative;
  z-index: 1;

  .feature-item{
    display: flex;
    align-items:center;
    margin: 30px;
    
    .feature-text {
      color: #4a2c70;
    }

    .feature-icon{
      width:48px;
      height:48px;
      border-radius: 12px;
      /* 深色图标块统一改为深紫，消除突兀纯黑 */
      background-color: #6b42a8;
      display: flex;
      justify-content: center;
      align-items: center;
      margin-right: 16px;
      box-shadow: 0 4px 10px rgba(107, 66, 168, 0.2);

      .el-icon{
        font-size:24px;
        color: #fff;
      }
    }

    .feature-text{
      h3{
        font-size:16px;
        margin:0 0 5px 0;
        font-weight: 600;
      }

      p{
        font-size: 14px;
        margin:0;
        opacity: 0.8;
      }
    }
  }
}

.login-footer{
  font-size:12px;
  opacity: 0.8;
  text-align: center;
  position:relative;
  z-index: 1;
  /* 页脚文字改用柔和紫色 */
  color: #5c388a;
}

.login-right{
  width: 60%;
  background-color: transparent;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
}

.login-form-container
{
  width: 360px;
  position: relative;
  z-index: 1;
}

.login-title{
  font-size: 28px;
  font-weight: 600;
  /* 标题主色改为深紫，统一主题 */
  color:#4a2c70;
  margin:0 0 8px 0;
}

.login-subtitle{
  font-size: 16px;
  color:#775599;
  margin:0 0  40px 0;
}

.login-form{
  .allow-warp{
    font-size: 14px;
    color:#775599;
  }
  .login-button{
    width: 100%;
    height: 48px;
    font-size: 16px;
    font-weight: 500;
    margin-top:10px;
    /* 按钮黄色渐变保留，文字替换紫色呼应搭配 */
    background: linear-gradient(to right, #ffe618, #e9d866);
    border:none;
    color: #4a2c70;

    &:hover{
      background: linear-gradient(to right, #ffe618, #ddcc5c);
    }

    &:disabled{
      background: linear-gradient(to right, #fff2b0, #f3e699);
      color: #8866aa;
    }
  }
}

.register-link{
  text-align: center;
  margin-top:20px;
  font-size: 14px;
  color:#775599;
}

.link{
  /* 链接黄紫调和，紫色高亮 */
  color: #6b42a8;
  text-decoration: none;
  cursor:pointer;
  &:hover{
    text-decoration: underline;
    color: #ffe618;
  }
}
</style>