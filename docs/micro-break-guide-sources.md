# 微休息动作指南：内容与图片来源

核验日期：2026-12-18。本文记录 App 内《微休息动作指南》的文字口径、来源和未采用候选，供以后核对、改文案或更换图片时使用。功能定位见 [PRODUCT.md](PRODUCT.md)，图片存放取舍见 [ADR-0006](adr/0006-local-guide-images.md)。

## 文字口径

### 收下巴

- **动作与剂量**：坐直、眼睛平视，把头轻轻向后收，不低头；每次保持约 5–10 秒，做 5 次。对应提醒里的「收下巴 5 次」，不修改通知。
- **帮助说明**：主要练颈前深层的稳定肌群，帮助头颈更稳地保持直立；对久坐时头前伸、颈后发紧可能有帮助；不能用来治疗颈椎病或头痛。
- **依据**：
  - [NHS Liverpool University Hospitals《Work Stretches》2024，第 10 页 Chin Tucks](https://www.uhliverpool.nhs.uk/application/files/4417/2769/2160/Work_Stretches.pdf)：坐或站，收下巴但不要低头，轻轻向后收；保持 5–10 秒，重复 5–10 次。App 取其中坐姿、保持 5–10 秒、重复 5 次（范围低端），并加入下面两处姿势限定。
  - [NHS Cambridge University Hospitals《Neck exercises and advice》](https://www.cuh.nhs.uk/patient-information/neck-exercises-and-advice/)：坐直、收下巴，颈背保持直立，不向前点头。
  - [NHS Whittington Health《Back and Neck Pain》](https://www.whittington.nhs.uk/Default.asp?c=47047&print=1)：把 chin tuck 归入 deep neck flexors（颈前深层屈肌）练习，并说明这类练习用于加强薄弱肌群、可能帮助减轻疼痛。App 用「主要练……」「可能有帮助」的保守表述，不写成确定疗效。

### 肩胛后缩

- **动作与剂量**：坐直，两侧肩胛骨轻轻向后、向下收，不耸肩、不挺腰；保持约 10 秒后放松。对应提醒里的「肩胛后缩 10 秒」。
- **帮助说明**：主要练肩胛骨周围的肌肉，帮助肩胛骨更稳地贴着胸廓；对久坐后含胸、圆肩、肩背发紧可能有帮助；不能替代肩颈疼痛的诊疗。
- **依据**：
  - [NHS Cambridge University Hospitals《Scapular stabilisation exercises》](https://www.cuh.nhs.uk/patient-information/scapular-stabilisation-exercises/)：坐高、坐直，把肩胛骨轻轻向后、向下收，保持 10 秒。这是页面中后续肩胛稳定练习前的 **scapula setting**，与 App 的坐姿无器械保持动作一致，也是 10 秒的直接依据。
  - [Mayo Clinic《Back exercises in 15 minutes a day》](https://www.mayoclinic.org/healthy-lifestyle/adult-health/in-depth/back-pain/art-20546859) 与 [Arthritis Foundation《Exercise at Your Desk》](https://www.arthritis.org/partnership/atwork/at-work-physical-activity/exercise-at-your-desk)：提供的肩胛后缩保持时间更短，分别为约 5 秒和 3–5 秒。可见「10 秒」有可信方案支持，但不是所有机构统一的医学规定，App 不这样宣称。

### 远眺 20 秒

- **说明**：把视线从屏幕上移开，望向约 6 米以外的远处物体，持续 20 秒；看远时自然地多眨几次眼。这是缓解数字用眼疲劳的日常习惯，不是近视的预防或治疗手段。
- **依据**：
  - [American Academy of Ophthalmology《Eye Strain and Sleepy Eyes》](https://www.aao.org/eye-health/diseases/what-is-eye-strain) 与 [《Computers, Digital Devices, and Eye Strain》](https://www.aao.org/eye-health/tips-prevention/computer-usage)（2024-06-27 更新）：20-20-20 规则是每 20 分钟把视线移到至少 20 英尺（约 6 米）外，持续至少 20 秒；看屏幕时眨眼减少，应有意识地多眨眼。
  - App 的提醒时间表固定为工作日 7 个时刻，**没有采用 AAO 的「每 20 分钟」频率**，只借用远眺距离、持续时间和眨眼提示，也不把 20-20-20 写成已证实的近视预防手段。

### 起身 2 分钟

- **说明**：站起来离开椅子，走动几步、去接杯水、走到窗边，或做几下轻柔伸展，约 2 分钟；以轻松舒适为度，不必突然做剧烈运动。这是打断久坐的小活动，不能抵消其余时间的久坐，也不能代替规律运动。
- **依据**：
  - [World Health Organization《WHO guidelines on physical activity and sedentary behaviour》2020](https://www.who.int/publications/i/item/9789240015128)：成人应限制久坐时间，用任何强度（包括轻强度）的身体活动替代久坐均有健康益处；同时指出证据不足以给出具体的久坐打断频率或时长。App 的 2 分钟来自既有提醒的可执行安排，不宣称是试验确定的预防剂量。
  - [NHS《Physical activity guidelines for adults aged 19 to 64》](https://www.nhs.uk/live-well/exercise/physical-activity-guidelines-for-adults-aged-19-to-64/)：建议减少久坐时间，用活动打断长时间不动。

## 示范图

两张最终采用图都是本机文件，不是仓库跟踪的资源。公开仓库只包含代码、文字和缺图降级逻辑。

| 动作 | 采用图片 | 来源与直链 | 本机文件与处理 |
| --- | --- | --- | --- |
| 收下巴 | Summit Orthopedics《Retraction / Chin Tuck》的真人彩色两格照片，左为起始、右为结束 | [来源页](https://www.summitortho.com/find-care/services-conditions/back-neck-spine/treatments/spine-exercises-library/retraction-chin-tuck/) · [原图](https://www.summitortho.com/wp-content/uploads/2016/02/ChinTuck_web_895x550.png) | 原图 895×550，存于 `artwork-src/micro-break-guide/chin_tuck_summitorthopedics_original.png`；App 压缩为 895×550 WebP（quality 88，约 41 KB），存于 `app/src/main/assets/micro_break_guide/chin_tuck.webp` |
| 肩胛后缩 | HealthCentral 的 Scapular Squeeze 背面双态插图，右图带红色向内箭头；画面为坐在床沿 | [来源页](https://remedyhealth.shorthandstories.com/your-guide-to-chronic-friendly-exercise-snacks/) · [原图](https://remedyhealth.shorthandstories.com/your-guide-to-chronic-friendly-exercise-snacks/assets/jQ5zp2wgXq/padula_hc_scapularsqueeze-4096x3095.jpg) | 原图 4096×3095、约 1.07 MB，存于 `artwork-src/micro-break-guide/scapular_retraction_healthcentral_original.jpg`；App 将长边缩到 1600 px 后存为 1600×1209 WebP（quality 82，约 111 KB），存于 `app/src/main/assets/micro_break_guide/scapular_retraction.webp` |

### 使用边界

- **只用图，不照搬图源页面的剂量。** Summit Orthopedics 原页面写的是站姿、保持 2 秒、10 次、2 组、每日 2 次；App 只借用它清楚的起始/结束头位，坐姿与 5–10 秒 × 5 次来自 NHS 文字。HealthCentral 原图是坐在床沿、强调向内夹；App 的「坐直、向后向下、不耸肩、保持约 10 秒」以 NHS 说明为准，图和中文标签负责帮助辨认方向。图片看不到的要求由页面文字补足。
- **版权**：两张图仍归各自出版方所有，不是开放许可。App 为个人自用、不公开分发，图片仅保存在本机且不进公开仓库；如果以后公开分发 App 或仓库，应换成开放许可或原创图。页面底部保留图源名称，方便替换与追溯。
- **没有采用的候选**：NHS Liverpool 的收下巴图只有 288×135，画面糊且只画上半身；Mayo Clinic 的 A/B 图 632×350、无箭头且不显示椅子，作为核对参考未打包；RP-210 为整张英文海报且非临床机构出品；Thrive、One Medical 等图文字遮挡多、动作差异较小；Physiopedia 的肩胛图特别许可不向他人开放。最终以「动作方向是否一眼看懂、能否看清起始和结束」为选图标准。
