//차단된 유저 목록 만드는 어뎁터

package com.jirashi.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.databinding.ItemSuspendedUserBinding
import com.jirashi.app.model.User

class SuspendedUserAdapter(
    private val userList: MutableList<User>,
    private val onUnblockClick: (String, Int) -> Unit // uid, position
) : RecyclerView.Adapter<SuspendedUserAdapter.SuspendedUserViewHolder>() {

    inner class SuspendedUserViewHolder(val binding: ItemSuspendedUserBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuspendedUserViewHolder {
        val binding = ItemSuspendedUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SuspendedUserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SuspendedUserViewHolder, position: Int) {
        val user = userList[position]

        holder.binding.apply {
            tvUserId.text = "\uD83C\uDD94 UID: ${user.id}"
            tvNickname.text = "닉네임: ${user.nickname}"

            btnUnblockUser.setOnClickListener {
                onUnblockClick(user.id, position)
            }
        }
    }

    override fun getItemCount(): Int = userList.size

    fun removeAt(position: Int) {
        userList.removeAt(position)
        notifyItemRemoved(position)
    }
}
