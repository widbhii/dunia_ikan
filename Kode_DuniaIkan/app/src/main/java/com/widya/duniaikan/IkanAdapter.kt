package com.widya.duniaikan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class IkanAdapter(
    private var daftarIkan: List<Ikan>
) : RecyclerView.Adapter<IkanAdapter.IkanViewHolder>() {

    class IkanViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val nama: TextView =
            itemView.findViewById(R.id.tvNamaIkan)

        val kategori: TextView =
            itemView.findViewById(R.id.tvKategori)

        val deskripsi: TextView =
            itemView.findViewById(R.id.tvDeskripsi)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): IkanViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ikan, parent, false)

        return IkanViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: IkanViewHolder,
        position: Int
    ) {
        val ikan = daftarIkan[position]

        holder.nama.text = ikan.nama
        holder.kategori.text = ikan.kategori
        holder.deskripsi.text = ikan.deskripsi
    }

    override fun getItemCount(): Int {
        return daftarIkan.size
    }

    fun filterData(dataBaru: List<Ikan>) {
        daftarIkan = dataBaru
        notifyDataSetChanged()
    }
}
