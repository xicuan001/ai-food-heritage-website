const foodImages = [
  'https://lh3.googleusercontent.com/aida-public/AB6AXuCjPINhhAvwKFEegqsAku7Gdt_bWOa4M_1bpjx4N4CImN391m7qva15X2Wq7288rlbza8w3eWwOsZrf_bwiKWMPYVLGQLBmpoCifeqBECVudziS2crtwuoUdFblgYJrdt3jwaYGTQmmELiifrauEjB1R0cbnT5gEJs1btTSqibEa3uwuk0xI7swQ_NO01lf9YqNfucMc8EprSHUz50j9gZ3d5Zb-4lLzkQkNNnQALl_kU9hAKpPrAS0fCpJy2R7IMq41QPjnWAW3tc',
  'https://lh3.googleusercontent.com/aida-public/AB6AXuCfWQFJPlIKMHNUDrWwmS1i2F-cy-TGsZ1VK7daYtDjnhtbEOyFT2VEoyoG9Rs8ExCH8sRI8XiU-lbUeXF6qgYCDhUnkZt1RUFDXuKeJWBsHK72kHTs8_XLWnuIiVNY9FFaAhjGj9hC0P_irdQQwkJHkpJM0lfAjsjugLo4mtJYfxo-2mG6kOEiMoXo3W_7r9vExmMufUA1-DlasOTgD2B_b869Ycl0Y84TEC1acJbjK7Lm-DzcJcTXFnn4FHN3y5YgfVqpD4B_fq0',
  'https://lh3.googleusercontent.com/aida-public/AB6AXuDP-a4TaMM7uO0GnZqVCUEjRRH0i1yU2K42CvK7o62iaB5KO-PIUOaYVI7_bKCKx23J5dLut-Et0d39kdSk-uWe6lvWp1efkNPhptZBvXR665v_z-t889rlEXo0P7DK9tArlnOjrEd8LhmOIIkXByonS2DmqeAZtwztGn4qmQMX43r81fZgimJdiZkgplGSZMV_xkoQY0SshLT--LVk1SLmRE-aDDd_rKHhVhywW4ZDVJBwzCvJIKbasWqGG_FBKZJrjktW2BtDf1w',
  'https://lh3.googleusercontent.com/aida-public/AB6AXuChGcXGXiDT8x1xEyoda8PmSc_ndv69fGO1cFeh_YHYFayAK5S4GPwMQQJ-UEBuEVNwZboPR6-kQlAoWEZaHePh11sP0jjvLLzs7g67VzpCAVwLlNMkwMODKSr10FLc98omGwycXkWEmM0IgBRQkZzFsKyXKR3D4mR0_NFLVAAtv2x2DbSRDzn-WMSq5UfdffPqgkgUUFAxCJeV8Fr34vmGr-LImAvorHfZfqvnlFK7zj9oof7VLzQyZo_3S7otRTxcKu1wznV-4II',
]

const placeImages = [
  'https://lh3.googleusercontent.com/aida-public/AB6AXuAuuLjICa_tEqV0ZbEj5FGyQmznKybGIb2gIqoOo9CLXFi4_m4-xWeuylpCMoCwISWg08pcPWjOOUfBNvU_XfKW0FDWs7QHydntdW3s_eoeswZplJGSqQ70Wf-wbrklGN0jxccClSAPpeAo3c-jFCi0MUKjNlvkZ9xYbX9rY0qgONrtVjtwWQkOY_ejvTOHQ_E3R8mK2NFfY2ioffKCs2wQD09FgVoJWc1O87LlruAxmMxD5_eHUO5OY9sRLinJPn4Z8cowXpFUoKk',
  'https://lh3.googleusercontent.com/aida-public/AB6AXuC5xEcnpAPZb6blvh8WnBYxpljJfJMu32q-WsMsDn8LGFhlg-UwqS3cHlaCBy-tGc8S0WeoxBZgGmGNOxmxLfatgw9S5JyjaeWzVepG5__gor5ieAWsjgaujQs8EqTcHImS-KG2Oxhf0h94Snsbp_1knA4UH0miDsp2r_A5g8asHiHxf34M8vAiD_r-5btpLVFxvRqEPbOu8XNNat3QejTLCqKMv_hhLGUD55XD9bTP4ZZ4tEiBtr04pl6YBdZ-fCJf_9BD31e3mXE',
]

const avatarImages = [
  'https://lh3.googleusercontent.com/aida-public/AB6AXuDBjp5PYU94UT0R3_dBFjCSkJ4Oga17RreyFJqxcmeQpytczAuvsowrSQfKODEKxvd_USq0pRWknLMpV_i2iwTD3NRC3oPs6_P8-wM9-c2maIfNofebPadLWikGYHQKtm68t8ZYlyhN1B9DgCdqzVeJcYcv23jLy1COHi65F6D11smlVwlh7N5hHMQZPl9aOSD8fboQe7f_oHqaJiNzCSnczUO3P1lTKtiDu9QkQcwXStmN1at62pXUBJtENQMkJuvBKyh39hDfR90',
  'https://lh3.googleusercontent.com/aida-public/AB6AXuCKVVbt-4YhGrYXw0CrxZfhKEulUI9W8atm27u7HFlho4AjCBzXxbvwh6vVPDr8_4VG9nchTIw3yF3gHVMCTwHkLgJlrgfC3A0sE3wcGifoek_AkiYN94gqoLvruU1V5BAtTN1MpQsPZ1PRnZSWkzdVJIXTrCVSHySe7fZS_7_nJJ-6SCTMnAxAZ_C2DhilbERWLm5sBcOocvpVwPWDKfQdOMV_i7Or7GI9-BTLTBtcZPD30Vb5imkYj3FufFRaFkPOHblwuvksH2c',
]

function hashIndex(seed = '', length) {
  return [...String(seed)].reduce((sum, item) => sum + item.charCodeAt(0), 0) % length
}

export function pickFoodImage(seed) {
  return foodImages[hashIndex(seed, foodImages.length)]
}

export function pickPlaceImage(seed) {
  return placeImages[hashIndex(seed, placeImages.length)]
}

export function pickAvatar(seed) {
  return avatarImages[hashIndex(seed, avatarImages.length)]
}

export function resolveMedia(url, seed, type = 'food') {
  if (url && !url.startsWith('/uploads')) {
    return url
  }
  if (url && url.startsWith('/uploads')) {
    return `${import.meta.env.VITE_API_BASE_URL || ''}${url}`
  }
  if (type === 'place') return pickPlaceImage(seed)
  if (type === 'avatar') return pickAvatar(seed)
  return pickFoodImage(seed)
}

export function onImageError(event, seed, type = 'food') {
  event.target.src = type === 'place' ? pickPlaceImage(seed) : type === 'avatar' ? pickAvatar(seed) : pickFoodImage(seed)
}
