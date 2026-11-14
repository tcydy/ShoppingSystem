const IMAGE_BASE_URL = import.meta.env.VITE_IMAGE_BASE_URL || '';

/**
 * 给图片相对路径加前缀
 * - 空值返回空字符串或占位图
 * - 拼上前缀
 */
export function resolveImageUrl(url, fallback = 'https://image.baidu.com/search/detail?ct=503316480&z=0&tn=baiduimagedetail&ipn=d&cl=2&cm=1&sc=0&sa=vs_ala_img_datu&lm=-1&ie=utf8&pn=0&rn=1&di=1&ln=0&word=%E5%BE%AE%E4%BF%A1%E9%BB%98%E8%AE%A4%E5%A4%B4%E5%83%8F%E5%8E%9F%E5%9B%BE&os=1151408879%2C787095212&cs=1774697471%2C3465113803&objurl=http%3A%2F%2Fimg3.doubanio.com%2Fview%2Fgroup_topic%2Fl%2Fpublic%2Fp403769333.jpg&bdtype=0&simid=1774697471%2C3465113803&pi=0&adpicid=0&timingneed=&spn=0&is=0%2C0&lid=fe19250c0005a171') {
  if (!url) return fallback;
  return `${IMAGE_BASE_URL}${url}`;
}